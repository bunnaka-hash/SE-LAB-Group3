package edu.itc.shop.testing;

import edu.itc.shop.service.Product;
import static edu.itc.shop.testing.ProductBuilder.aProduct;

public final class Products {
    private Products() {}

    public static Product keyboard() {
        return aProduct().withSku("KB-01").withName("Mechanical Keyboard")
                         .withPriceCents(4990).withStock(5).build();
    }

    public static Product soldOutMouse() {
        return aProduct().withSku("MS-01").withName("Wireless Mouse")
                         .withPriceCents(2500).withStock(0).build();
    }
}