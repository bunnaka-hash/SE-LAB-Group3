package edu.itc.shop.service;

import java.io.IOException;

import edu.itc.shop.domain.Money;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.restclient.test.autoconfigure.RestClientTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.client.MockRestServiceServer;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withException;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withServerError;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

@RestClientTest(PriceClient.class)
@TestPropertySource(properties = "shop.price-api.base-url=")   // relative URLs hit the mock server
class PriceClientTest {

    @Autowired
    PriceClient client;

    @Autowired
    MockRestServiceServer server;

    @Test
    void parsesThePrice() {
        server.expect(requestTo("/prices/KB-01"))
              .andExpect(method(HttpMethod.GET))
              .andRespond(withSuccess("""
                  {"sku":"KB-01","amount":"49.90","currency":"EUR"}
                  """, MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice("KB-01")).isEqualTo(Money.of("49.90"));
        server.verify();
    }

    @Test
    void acceptsTheAmountAsAJsonNumber() {
        server.expect(requestTo("/prices/MS-01"))
              .andRespond(withSuccess("""
                  {"sku":"MS-01","amount":19.9,"currency":"EUR","source":"ignored"}
                  """, MediaType.APPLICATION_JSON));

        assertThat(client.currentPrice("MS-01")).isEqualTo(Money.of("19.90"));
        server.verify();
    }

    @Test
    void serverErrorBecomesPriceUnavailable() {
        server.expect(requestTo("/prices/KB-01"))
              .andRespond(withServerError());

        assertThatThrownBy(() -> client.currentPrice("KB-01"))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessage("The price API answered 500 for KB-01");
        server.verify();
    }

    @Test
    void unreachableApiBecomesPriceUnavailable() {
        server.expect(requestTo("/prices/KB-01"))
              .andRespond(withException(new IOException("Connection refused")));

        assertThatThrownBy(() -> client.currentPrice("KB-01"))
                .isInstanceOf(PriceUnavailableException.class)
                .hasMessageStartingWith("The price API cannot be reached");
        server.verify();
    }
}
