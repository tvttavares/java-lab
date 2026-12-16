package lab.essentials.orders.service;

import java.util.Comparator;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.domain.Category;
import lab.essentials.orders.domain.Customer;
import lab.essentials.orders.domain.OrderItem;
import lab.essentials.orders.domain.Product;
import lab.essentials.orders.domain.PurchaseOrder;

final class Views {
    private Views() {
    }

    static Dtos.CustomerResponse customer(Customer value) {
        return new Dtos.CustomerResponse(value.getId(), value.getName(), value.getEmail(), value.getPhone());
    }

    static Dtos.CategoryResponse category(Category value) {
        return new Dtos.CategoryResponse(value.getId(), value.getName());
    }

    static Dtos.ProductResponse product(Product value) {
        return new Dtos.ProductResponse(value.getId(), value.getName(), value.getDescription(), value.getPrice(),
                value.getImageUrl(), value.getCategories().stream()
                .sorted(Comparator.comparing(Category::getId)).map(Views::category).toList());
    }

    static Dtos.OrderResponse order(PurchaseOrder value) {
        var items = value.getItems().stream().sorted(Comparator.comparing(OrderItem::getId))
                .map(item -> new Dtos.ItemResponse(item.getProduct().getId(), item.getProduct().getName(),
                        item.getQuantity(), item.getPrice(), item.getSubtotal())).toList();
        var payment = value.getPayment() == null ? null
                : new Dtos.PaymentResponse(value.getPayment().getId(), value.getPayment().getMoment());
        return new Dtos.OrderResponse(value.getId(), value.getMoment(), value.getStatus(),
                customer(value.getCustomer()), items, payment, value.getTotal());
    }
}
