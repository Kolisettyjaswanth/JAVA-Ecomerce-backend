package com.hcl.store;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductRepository products;

    public ProductController(ProductRepository products) {
        this.products = products;
    }

    @GetMapping
    public List<Product> list() {
        return products.findAll(Sort.by("id"));
    }

    @GetMapping("/{id}")
    public Product get(@PathVariable Long id) {
        return products.findById(id).orElseThrow(() ->
            new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product create(@Valid @RequestBody Product input) {
        input.id = null;
        return products.save(input);
    }

    @PutMapping("/{id}")
    @Transactional
    public Product replace(@PathVariable Long id, @Valid @RequestBody Product input) {
        Product existing = get(id);
        existing.title = input.title;
        existing.price = input.price;
        existing.description = input.description;
        existing.category = input.category;
        existing.image = input.image;
        existing.rating = input.rating;
        return existing;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void delete(@PathVariable Long id) {
        products.delete(get(id));
    }
}
