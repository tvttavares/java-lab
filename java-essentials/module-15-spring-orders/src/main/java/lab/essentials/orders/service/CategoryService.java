package lab.essentials.orders.service;

import java.util.List;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.domain.Category;
import lab.essentials.orders.exception.ResourceNotFoundException;
import lab.essentials.orders.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<Dtos.CategoryResponse> findAll() { return repository.findAll().stream().map(Views::category).toList(); }
    @Transactional(readOnly = true)
    public Dtos.CategoryResponse find(long id) { return Views.category(entity(id)); }
    @Transactional
    public Dtos.CategoryResponse create(Dtos.CategoryRequest request) {
        return Views.category(repository.saveAndFlush(new Category(request.name())));
    }
    @Transactional
    public Dtos.CategoryResponse update(long id, Dtos.CategoryRequest request) {
        Category category = entity(id);
        category.rename(request.name());
        repository.flush();
        return Views.category(category);
    }
    @Transactional
    public void delete(long id) {
        repository.delete(entity(id));
        repository.flush();
    }
    private Category entity(long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }
}
