package lab.essentials.orders.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.service.CategoryService;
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
@RequestMapping("/api/categories")
@Tag(name = "Categories", description = "Create and manage product categories.")
public class CategoryController {
    private final CategoryService service;
    public CategoryController(CategoryService service) { this.service = service; }

    @Operation(summary = "List categories")
    @GetMapping public List<Dtos.CategoryResponse> findAll() { return service.findAll(); }

    @Operation(summary = "Find a category")
    @GetMapping("/{id}") public Dtos.CategoryResponse find(@PathVariable long id) { return service.find(id); }

    @Operation(summary = "Create a category")
    @ApiResponse(responseCode = "201", description = "Category created")
    @PostMapping public ResponseEntity<Dtos.CategoryResponse> create(@Valid @RequestBody Dtos.CategoryRequest request) {
        Dtos.CategoryResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace category details")
    @PutMapping("/{id}") public Dtos.CategoryResponse update(@PathVariable long id, @Valid @RequestBody Dtos.CategoryRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete a category", description = "Categories referenced by products cannot be deleted.")
    @ApiResponse(responseCode = "204", description = "Category deleted")
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
