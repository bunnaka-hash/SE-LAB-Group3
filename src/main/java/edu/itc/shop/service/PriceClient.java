package edu.itc.shop.service;

import java.math.BigDecimal;
import java.util.Currency;

import edu.itc.shop.domain.Money;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

/**
 * Asks the external price API what a product costs today.
 *
 * <p>The request is {@code GET /prices/{sku}}. The answer is JSON such as
 * {@code {"sku":"KB-01","amount":"49.90","currency":"EUR"}}; this client reads {@code amount}
 * (a JSON string or a JSON number) and {@code currency}, and nothing else.
 *
 * <p>If the price API answers with a 5xx status, or cannot be reached at all, the result is a
 * {@link PriceUnavailableException}.
 */
@Component
public class PriceClient {

    private final RestClient rest;

    /** Used by Spring: the base URL comes from the property {@code shop.price-api.base-url}. */
    @Autowired
    public PriceClient(RestClient.Builder builder, @Value("${shop.price-api.base-url}") String baseUrl) {
        this(builder.baseUrl(baseUrl).build());
    }

    /** For a client you build yourself, for example {@code new PriceClient(RestClient.create(url))}. */
    public PriceClient(RestClient rest) {
        this.rest = rest;
    }

    public Money currentPrice(String sku) {
        try {
            Price price = rest.get()
                    .uri("/prices/{sku}", sku)
                    .accept(MediaType.APPLICATION_JSON)
                    .retrieve()
                    .onStatus(HttpStatusCode::is5xxServerError, (request, response) -> {
                        throw new PriceUnavailableException(
                                "The price API answered " + response.getStatusCode().value() + " for " + sku);
                    })
                    .body(Price.class);
            return new Money(price.amount(), Currency.getInstance(price.currency()));
        } catch (ResourceAccessException ex) {
            throw new PriceUnavailableException("The price API cannot be reached: " + ex.getMessage());
        }
    }

    /** The part of the answer this client uses. */
    private record Price(BigDecimal amount, String currency) {
    }
}
