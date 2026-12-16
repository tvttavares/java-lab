package lab.essentials.orders.controller;

import jakarta.validation.Valid;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.net.URI;
import java.util.List;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/orders")
@Tag(name = "Orders", description = "Create orders, record payments, and manage status.")
public class OrderController {
    private final OrderService service;
    public OrderController(OrderService service) { this.service = service; }

    @Operation(summary = "List orders")
    @GetMapping public List<Dtos.OrderResponse> findAll() { return service.findAll(); }

    @Operation(summary = "Find an order")
    @GetMapping("/{id}") public Dtos.OrderResponse find(@PathVariable long id) { return service.find(id); }

    @Operation(summary = "Create an order", description = "Prices are copied from products when the order is created.")
    @ApiResponse(responseCode = "201", description = "Order created")
    @PostMapping public ResponseEntity<Dtos.OrderResponse> create(@Valid @RequestBody Dtos.OrderRequest request) {
        Dtos.OrderResponse created = service.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @Operation(summary = "Record a payment", description = "Only unpaid orders awaiting payment can be paid.")
    @PostMapping("/{id}/payment") public ResponseEntity<Dtos.OrderResponse> pay(
            @PathVariable long id, @Valid @RequestBody Dtos.PaymentRequest request) {
        return ResponseEntity.ok(service.pay(id, request));
    }

    @Operation(summary = "Change order status", description = "Waiting orders can be canceled; paid orders can be shipped; shipped orders can be delivered.")
    @PatchMapping("/{id}/status") public Dtos.OrderResponse updateStatus(
            @PathVariable long id, @Valid @RequestBody Dtos.StatusRequest request) {
        return service.changeStatus(id, request);
    }

    @Operation(summary = "Delete an order", description = "Also deletes its items and payment, but not shared products or the customer.")
    @ApiResponse(responseCode = "204", description = "Order deleted")
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
