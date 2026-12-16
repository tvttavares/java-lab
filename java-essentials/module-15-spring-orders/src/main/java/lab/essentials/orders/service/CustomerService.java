package lab.essentials.orders.service;

import java.util.List;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.domain.Customer;
import lab.essentials.orders.exception.ResourceNotFoundException;
import lab.essentials.orders.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {
    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Dtos.CustomerResponse> findAll() { return repository.findAll().stream().map(Views::customer).toList(); }

    @Transactional(readOnly = true)
    public Dtos.CustomerResponse find(long id) { return Views.customer(entity(id)); }

    @Transactional
    public Dtos.CustomerResponse create(Dtos.CustomerRequest request) {
        return Views.customer(repository.saveAndFlush(new Customer(request.name(), request.email(), request.phone())));
    }

    @Transactional
    public Dtos.CustomerResponse update(long id, Dtos.CustomerRequest request) {
        Customer customer = entity(id);
        customer.update(request.name(), request.email(), request.phone());
        repository.flush();
        return Views.customer(customer);
    }

    @Transactional
    public void delete(long id) {
        repository.delete(entity(id));
        repository.flush();
    }

    private Customer entity(long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer", id));
    }
}
