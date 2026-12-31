package com.wipro.talentnext.product;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductRepository repository;

    public ProductController(ProductRepository repository) {
        this.repository = repository;
    }

    @Operation(summary = "Create product", description = "Creates a product in the in-memory H2 database.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @io.swagger.v3.oas.annotations.media.Content(examples =
                    @io.swagger.v3.oas.annotations.media.ExampleObject(
                            value = "{\"name\":\"Keyboard\",\"description\":\"Mechanical keyboard\",\"price\":79.99,\"stock\":10}"))),
            responses = @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201", description = "Product created",
                    content = @io.swagger.v3.oas.annotations.media.Content(examples =
                    @io.swagger.v3.oas.annotations.media.ExampleObject(
                            value = "{\"id\":1,\"name\":\"Keyboard\",\"description\":\"Mechanical keyboard\",\"price\":79.99,\"stock\":10}"))))
    @PostMapping
    public ResponseEntity<Product> create(@Valid @RequestBody ProductRequest request) {
        Product saved = repository.save(new Product(
                request.name(), request.description(), request.price(), request.stock()));
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(saved.getId()).toUri();
        return ResponseEntity.created(location).body(saved);
    }

    @Operation(summary = "List products")
    @GetMapping
    public List<Product> findAll() {
        return repository.findAll();
    }

    @Operation(summary = "Get product by ID")
    @GetMapping("/{id}")
    public Product findById(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product " + id + " was not found"));
    }

    @Operation(summary = "Update product")
    @PutMapping("/{id}")
    public Product update(@PathVariable Long id, @Valid @RequestBody ProductRequest request) {
        Product product = findById(id);
        product.update(request.name(), request.description(), request.price(), request.stock());
        return repository.save(product);
    }

    @Operation(summary = "Delete product")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        repository.delete(findById(id));
        return ResponseEntity.noContent().build();
    }
}
