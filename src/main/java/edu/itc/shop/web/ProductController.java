package edu.itc.shop.web;

import java.net.URI;
import java.util.List;

import edu.itc.shop.service.ProductService;
import edu.itc.shop.web.dto.CreateProduct;
import edu.itc.shop.web.dto.ProductDto;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * The REST API for products. Every request needs a JWT; POST and PATCH also need the role ADMIN
 * (see {@code SecurityConfig}).
 *
 * <pre>
 * GET   /api/products            all products
 * GET   /api/products?q=key      products whose name contains "key"
 * GET   /api/products/{id}       one product, or 404
 * POST  /api/products            create a product: 201 and a Location header, or 400
 * PATCH /api/products/{id}/stock?delta=-2    change the stock, or 409
 * </pre>
 */
@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<ProductDto> search(@RequestParam(name = "q", required = false) String query) {
        return service.search(query);
    }

    @GetMapping("/{id}")
    public ProductDto get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    public ResponseEntity<ProductDto> create(@Valid @RequestBody CreateProduct request) {
        ProductDto created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PatchMapping("/{id}/stock")
    public ProductDto restock(@PathVariable long id, @RequestParam int delta) {
        return service.restock(id, delta);
    }
}
