package edu.itc.shop.service;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.PactSpecVersion;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import edu.itc.shop.domain.Money;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "price-api", pactVersion = PactSpecVersion.V4)
class PriceClientPactTest {

    @Pact(consumer = "shop", provider = "price-api")
    V4Pact price(PactDslWithProvider builder) {
        return builder
                .given("a price exists for KB-01")
                .uponReceiving("a request for the price of KB-01")
                .path("/prices/KB-01")
                .method("GET")
                .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                        .stringType("amount", "49.90")
                        .stringType("currency", "EUR"))
                .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "price")
    void readsThePrice(MockServer server) {
        PriceClient client = new PriceClient(RestClient.create(server.getUrl()));

        assertThat(client.currentPrice("KB-01")).isEqualTo(Money.of("49.90"));
    }
}