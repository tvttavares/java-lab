package lab.essentials.orders.service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.domain.Category;
import lab.essentials.orders.domain.Product;
import lab.essentials.orders.exception.ResourceNotFoundException;
import lab.essentials.orders.repository.CategoryRepository;
import lab.essentials.orders.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductService {
    private final ProductRepository products;
    private final CategoryRepository categories;

    public ProductService(ProductRepository products, CategoryRepository categories) {
        this.products = products;
        this.categories = categories;
    }

    @Transactional(readOnly = true)
    public List<Dtos.ProductResponse> findAll() { return products.findAll().stream().map(Views::product).toList(); }
    @Transactional(readOnly = true)
    public Dtos.ProductResponse find(long id) { return Views.product(entity(id)); }
    @Transactional
    public Dtos.ProductResponse create(Dtos.ProductRequest request) {
        Product product = new Product(request.name(), request.description(), request.price(), request.imageUrl(),
                resolveCategories(request.categoryIds()));
        return Views.product(products.saveAndFlush(product));
    }
    @Transactional
    public Dtos.ProductResponse update(long id, Dtos.ProductRequest request) {
        Product product = entity(id);
        product.update(request.name(), request.description(), request.price(), request.imageUrl(),
                resolveCategories(request.categoryIds()));
        products.flush();
        return Views.product(product);
    }
    @Transactional
    public void delete(long id) {
        products.delete(entity(id));
        products.flush();
    }
    private Product entity(long id) {
        return products.findById(id).orElseThrow(() -> new ResourceNotFoundException("Product", id));
    }
    private Set<Category> resolveCategories(Set<Long> ids) {
        Set<Category> resolved = new LinkedHashSet<>();
        for (Long id : ids) {
            resolved.add(categories.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id)));
        }
        return resolved;
    }
}
