package lab.essentials.orders.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.service.ProductService;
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
@Tag(name = "Products", description = "Create and manage products and their categories.")
public class ProductController {
    private final ProductService service;
    public ProductController(ProductService service) { this.service = service; }

    @Operation(summary = "List products")
    @GetMapping public List<Dtos.ProductResponse> findAll() { return service.findAll(); }

    @Operation(summary = "Find a product")
    @GetMapping("/{id}") public Dtos.ProductResponse find(@PathVariable long id) { return service.find(id); }

    @Operation(summary = "Create a product")
    @ApiResponse(responseCode = "201", description = "Product created")
    @PostMapping public ResponseEntity<Dtos.ProductResponse> create(@Valid @RequestBody Dtos.ProductRequest request) {
        Dtos.ProductResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace product details and categories")
    @PutMapping("/{id}") public Dtos.ProductResponse update(@PathVariable long id, @Valid @RequestBody Dtos.ProductRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete a product", description = "Products referenced by order items cannot be deleted.")
    @ApiResponse(responseCode = "204", description = "Product deleted")
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
