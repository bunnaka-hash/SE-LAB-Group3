package edu.itc.shop.service;

import java.time.Clock;
import java.util.List;

import edu.itc.shop.domain.Money;
import edu.itc.shop.domain.Product;
import edu.itc.shop.repository.ProductRepository;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * The use cases around products: create one, read one, search, change the stock.
 */
@Service
public class ProductService {

    private final ProductRepository repo;
    private final PriceClient prices;
    private final Clock clock;

    public ProductService(ProductRepository repo, PriceClient prices, Clock clock) {
        this.repo = repo;
        this.prices = prices;
        this.clock = clock;
    }

    /**
     * Creates a product. Its price is the current price from the price API, and its creation time is
     * "now" on the clock. The price is fetched first: when the price API fails with a
     * {@link PriceUnavailableException}, nothing is saved.
     */
    public ProductDto create(CreateProduct request) {
        Money price = prices.currentPrice(request.sku());
        Product product = new Product(request.sku(), request.name(), toCents(price));
        product.created(clock.instant());
        return ProductDto.from(repo.save(product));
    }

    /** The product with this id, or a {@link ProductNotFoundException}. */
    public ProductDto get(long id) {
        return repo.findById(id).map(ProductDto::from).orElseThrow(() -> new ProductNotFoundException(id));
    }

    /**
     * The products whose name contains {@code query}; upper and lower case do not matter, and neither do
     * spaces before or after the text. Without a query ({@code null} or only spaces) all products.
     */
    public List<ProductDto> search(String query) {
        List<Product> found = query == null || query.isBlank()
                ? repo.findAll()
                : repo.findByNameContainingIgnoreCase(query);
        return found.stream().map(ProductDto::from).toList();
    }

    /**
     * Adds {@code delta} units to the stock of a product; a negative delta removes units.
     * The stock never goes below zero: removing more units than there are is an
     * {@link InsufficientStockException} and changes nothing. Removing all units is allowed.
     */
    @Transactional
    public ProductDto restock(long id, int delta) {
        Product product = repo.findById(id).orElseThrow(() -> new ProductNotFoundException(id));
        // how many units are on the shelf just before the last requested unit is taken
        int beforeLastUnit = product.stock() + delta + 1;
        if (beforeLastUnit < 0) {
            throw new InsufficientStockException(id, product.stock(), -delta);
        }
        product.changeStock(delta);
        repo.save(product);
        return ProductDto.from(product);
    }

    private static int toCents(Money price) {
        return price.amount().movePointRight(2).intValueExact();
    }
}
