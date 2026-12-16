package lab.essentials.orders.api;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import lab.essentials.orders.domain.OrderStatus;

/** Transport types are deliberately separate from JPA entities. */
public final class Dtos {
    private Dtos() {
    }

    public record CustomerRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Email @Size(max = 150) String email,
            @NotBlank @Size(max = 30) String phone) { }
    public record CustomerResponse(Long id, String name, String email, String phone) { }

    public record CategoryRequest(@NotBlank @Size(max = 100) String name) { }
    public record CategoryResponse(Long id, String name) { }

    public record ProductRequest(
            @NotBlank @Size(max = 100) String name,
            @NotBlank @Size(max = 500) String description,
            @NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal price,
            @NotNull @Size(max = 500) String imageUrl,
            @NotEmpty Set<@NotNull @Positive Long> categoryIds) { }
    public record ProductResponse(Long id, String name, String description, BigDecimal price,
                                  String imageUrl, List<CategoryResponse> categories) { }

    public record ItemRequest(@NotNull @Positive Long productId, @NotNull @Positive Integer quantity) { }
    public record OrderRequest(@NotNull @Positive Long customerId,
                               @NotEmpty @Size(max = 100) List<@NotNull @Valid ItemRequest> items) { }
    public record StatusRequest(@NotNull OrderStatus status) { }
    public record PaymentRequest(@NotNull Instant moment) { }
    public record ItemResponse(Long productId, String productName, int quantity, BigDecimal price,
                               BigDecimal subtotal) { }
    public record PaymentResponse(Long id, Instant moment) { }
    public record OrderResponse(Long id, Instant moment, OrderStatus status, CustomerResponse customer,
                                List<ItemResponse> items, PaymentResponse payment, BigDecimal total) { }
}
