package lab.essentials.orders.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.service.CustomerService;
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
@RequestMapping("/api/customers")
@Tag(name = "Customers", description = "Create and manage customer records.")
public class CustomerController {
    private final CustomerService service;
    public CustomerController(CustomerService service) { this.service = service; }

    @Operation(summary = "List customers")
    @GetMapping public List<Dtos.CustomerResponse> findAll() { return service.findAll(); }

    @Operation(summary = "Find a customer")
    @GetMapping("/{id}") public Dtos.CustomerResponse find(@PathVariable long id) { return service.find(id); }

    @Operation(summary = "Create a customer")
    @ApiResponse(responseCode = "201", description = "Customer created")
    @PostMapping public ResponseEntity<Dtos.CustomerResponse> create(@Valid @RequestBody Dtos.CustomerRequest request) {
        Dtos.CustomerResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Replace customer details")
    @PutMapping("/{id}") public Dtos.CustomerResponse update(@PathVariable long id, @Valid @RequestBody Dtos.CustomerRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete a customer", description = "Customers referenced by orders cannot be deleted.")
    @ApiResponse(responseCode = "204", description = "Customer deleted")
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
