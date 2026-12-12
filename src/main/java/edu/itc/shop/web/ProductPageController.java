package edu.itc.shop.web;

import java.math.BigDecimal;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.util.MoneyFormatter;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.server.ResponseStatusException;

/**
 * The public product page, {@code /products/{sku}}: an HTML page (template {@code product.html}) with the
 * name, the formatted price, the stock and an "Add to cart" button. No login is needed.
 * An unknown SKU is a 404.
 */
@Controller
public class ProductPageController {

    private final ProductRepository products;
    private final MoneyFormatter formatter;

    public ProductPageController(ProductRepository products, MoneyFormatter formatter) {
        this.products = products;
        this.formatter = formatter;
    }

    @GetMapping("/products/{sku}")
    public String product(@PathVariable String sku, Model model) {
        Product product = products.findBySku(sku)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No product with SKU " + sku));
        Money price = new Money(BigDecimal.valueOf(product.priceCents(), 2), Money.EUR);
        model.addAttribute("sku", product.sku());
        model.addAttribute("name", product.name());
        model.addAttribute("price", formatter.format(price));
        model.addAttribute("stock", product.stock());
        return "product";
    }
}
