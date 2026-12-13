package edu.itc.shop.e2e;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.microsoft.playwright.options.AriaRole;
import edu.itc.shop.repository.ProductRepository;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static edu.itc.shop.testing.ProductBuilder.aProduct;

@Tag("e2e")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ProductPageE2E {

    @LocalServerPort
    int port;
    @Autowired
    ProductRepository repo;

    @Test
    void addsProductToCart() {
        // In stock, otherwise "Add to cart" is disabled
        repo.save(aProduct()
                .withSku("KB-01")
                .withName("Mechanical Keyboard")
                .withPriceCents(4990)
                .withStock(5)
                .build());

        try (Playwright playwright = Playwright.create();
                Browser browser = playwright.chromium().launch()) {
            Page page = browser.newPage();
            page.navigate("http://localhost:" + port + "/products/KB-01");

            assertThat(page.getByRole(AriaRole.HEADING)).hasText("Mechanical Keyboard");
            assertThat(page.getByTestId("price")).containsText("49,90");

            page.getByRole(AriaRole.BUTTON,
                    new Page.GetByRoleOptions().setName("Add to cart")).click();

            assertThat(page.getByTestId("cart-count")).hasText("1");
        }
    }
}