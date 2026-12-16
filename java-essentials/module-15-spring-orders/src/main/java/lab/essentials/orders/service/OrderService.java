package lab.essentials.orders.service;

import java.time.Clock;
import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.domain.Customer;
import lab.essentials.orders.domain.OrderStatus;
import lab.essentials.orders.domain.Product;
import lab.essentials.orders.domain.PurchaseOrder;
import lab.essentials.orders.exception.ConflictException;
import lab.essentials.orders.exception.ResourceNotFoundException;
import lab.essentials.orders.repository.CustomerRepository;
import lab.essentials.orders.repository.OrderRepository;
import lab.essentials.orders.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {
    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final ProductRepository products;
    private final Clock clock;

    public OrderService(OrderRepository orders, CustomerRepository customers, ProductRepository products, Clock clock) {
        this.orders = orders;
        this.customers = customers;
        this.products = products;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public List<Dtos.OrderResponse> findAll() { return orders.findAll().stream().map(Views::order).toList(); }
    @Transactional(readOnly = true)
    public Dtos.OrderResponse find(long id) { return Views.order(entity(id)); }

    @Transactional
    public Dtos.OrderResponse create(Dtos.OrderRequest request) {
        Customer customer = customers.findById(request.customerId())
                .orElseThrow(() -> new ResourceNotFoundException("Customer", request.customerId()));
        PurchaseOrder order = new PurchaseOrder(Instant.now(clock), OrderStatus.WAITING_PAYMENT, customer);
        Set<Long> productIds = new HashSet<>();
        for (Dtos.ItemRequest item : request.items()) {
            if (!productIds.add(item.productId())) {
                throw new ConflictException("A product can appear only once in an order");
            }
            Product product = products.findById(item.productId())
                    .orElseThrow(() -> new ResourceNotFoundException("Product", item.productId()));
            order.addItem(product, item.quantity());
        }
        return Views.order(orders.saveAndFlush(order));
    }

    @Transactional
    public Dtos.OrderResponse pay(long id, Dtos.PaymentRequest request) {
        PurchaseOrder order = entity(id);
        if (order.getStatus() != OrderStatus.WAITING_PAYMENT || order.getPayment() != null) {
            throw new ConflictException("Only an unpaid order awaiting payment can be paid");
        }
        order.addPayment(request.moment());
        order.changeStatus(OrderStatus.PAID);
        orders.flush();
        return Views.order(order);
    }

    @Transactional
    public Dtos.OrderResponse changeStatus(long id, Dtos.StatusRequest request) {
        PurchaseOrder order = entity(id);
        boolean valid = switch (order.getStatus()) {
            case WAITING_PAYMENT -> request.status() == OrderStatus.CANCELED;
            case PAID -> request.status() == OrderStatus.SHIPPED;
            case SHIPPED -> request.status() == OrderStatus.DELIVERED;
            case DELIVERED, CANCELED -> false;
        };
        if (!valid) {
            throw new ConflictException("Invalid order status transition");
        }
        order.changeStatus(request.status());
        orders.flush();
        return Views.order(order);
    }

    @Transactional
    public void delete(long id) {
        orders.delete(entity(id));
        orders.flush();
    }

    private PurchaseOrder entity(long id) {
        return orders.findById(id).orElseThrow(() -> new ResourceNotFoundException("Order", id));
    }
}
