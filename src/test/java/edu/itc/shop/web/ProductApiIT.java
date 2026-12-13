package edu.itc.shop.web;

import java.net.URI;
import java.util.List;
import java.util.Map;

import edu.itc.shop.domain.Money;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.service.PriceClient;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;

/**
 * The whole application on a random port: real HTTP, real security chain, real JPA on H2 (profile "test").
 * Only the external price API is replaced, because no price server runs during the build.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@ActiveProfiles("test")
class ProductApiIT {

    @Autowired
    TestRestTemplate rest;

    @Autowired
    JwtService jwt;

    @MockitoBean
    PriceClient priceClient;

    @Test
    void createThenFetchRoundTrip() {
        given(priceClient.currentPrice(anyString())).willReturn(Money.of("49.90"));
        HttpHeaders admin = bearer(jwt.issue("admin", List.of("ROLE_ADMIN")));

        ResponseEntity<ProductDto> created = rest.exchange("/api/products", HttpMethod.POST,
                new HttpEntity<>(new CreateProduct("HS-01", "Headset"), admin), ProductDto.class);

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        URI location = created.getHeaders().getLocation();
        assertThat(location).isNotNull();
        assertThat(location.getPath()).isEqualTo("/api/products/" + created.getBody().id());

        ResponseEntity<ProductDto> fetched = rest.exchange(location, HttpMethod.GET,
                new HttpEntity<>(admin), ProductDto.class);

        assertThat(fetched.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(fetched.getBody().name()).isEqualTo("Headset");
        assertThat(fetched.getBody().sku()).isEqualTo("HS-01");
        assertThat(fetched.getBody().priceCents()).isEqualTo(4990);
    }

    @Test
    void unknownProductIsA404ProblemDetail() {
        HttpHeaders user = bearer(jwt.issue("alice", List.of("ROLE_USER")));

        ResponseEntity<Map> response = rest.exchange("/api/products/999", HttpMethod.GET,
                new HttpEntity<>(user), Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getHeaders().getContentType()).hasToString("application/problem+json");
        assertThat(response.getBody()).containsEntry("detail", "Product 999 not found");
    }

    private static HttpHeaders bearer(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);
        return headers;
    }
}
