package edu.itc.shop;

import java.time.Clock;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.security.JwtService;
import edu.itc.shop.service.TaxTable;
import edu.itc.shop.util.MoneyFormatter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.web.servlet.function.RouterFunction;
import org.springframework.web.servlet.function.RouterFunctions;
import org.springframework.web.servlet.function.ServerResponse;

/**
 * Starts the shop and declares the few beans that have no class of their own.
 */
@SpringBootApplication
public class ShopApplication {

    private static final Logger log = LoggerFactory.getLogger(ShopApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(ShopApplication.class, args);
    }

    /** The time source of the application. A test passes {@code Clock.fixed(...)} instead. */
    @Bean
    Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    TaxTable taxTable() {
        return TaxTable.load("eu-2026");
    }

    /** The shop shows prices the German way: 49,90 €. */
    @Bean
    MoneyFormatter moneyFormatter() {
        return new MoneyFormatter(Locale.GERMANY);
    }

    // ------------------------------------------------------------------------------------------------
    // Everything below exists only in the "dev" profile, which "./mvnw spring-boot:run" switches on.
    // ------------------------------------------------------------------------------------------------

    /** Three demo products, and two demo tokens in the log so that you can call the API at once. */
    @Bean
    @Profile("dev")
    CommandLineRunner demoData(ProductRepository products, JwtService jwt, Clock clock) {
        return args -> {
            for (Product product : List.of(
                    new Product("KB-01", "Mechanical Keyboard", 4990, 5),
                    new Product("MS-01", "Mouse", 1990, 0),
                    new Product("CB-01", "USB-C cable", 790, 25))) {
                product.created(clock.instant());
                products.save(product);
            }
            log.info("Demo token, user alice (ROLE_USER):  {}", jwt.issue("alice", List.of("ROLE_USER")));
            log.info("Demo token, user admin (ROLE_ADMIN): {}", jwt.issue("admin", List.of("ROLE_ADMIN")));
            log.info("Product page: http://localhost:8080/products/KB-01");
        };
    }

    /**
     * A stand-in for the external price API: every product costs 49.90. In the dev profile the
     * application asks itself, so creating a product works without a second server.
     */
    @Bean
    @Profile("dev")
    RouterFunction<ServerResponse> demoPriceApi() {
        return RouterFunctions.route()
                .GET("/prices/{sku}", request -> ServerResponse.ok().body(Map.of(
                        "sku", request.pathVariable("sku"),
                        "amount", "49.90",
                        "currency", "EUR")))
                .build();
    }
}
