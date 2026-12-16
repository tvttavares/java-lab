package lab.essentials.orders.service;

import java.util.Optional;
import lab.essentials.orders.api.Dtos;
import lab.essentials.orders.domain.Category;
import lab.essentials.orders.exception.ResourceNotFoundException;
import lab.essentials.orders.repository.CategoryRepository;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CategoryServiceTest {
    @Test
    void updateMutatesTheManagedEntityAndFlushesTheRepository() {
        CategoryRepository repository = mock(CategoryRepository.class);
        Category existing = new Category("Before");
        when(repository.findById(42L)).thenReturn(Optional.of(existing));

        Dtos.CategoryResponse result = new CategoryService(repository).update(42, new Dtos.CategoryRequest("After"));

        assertEquals("After", result.name());
        assertEquals("After", existing.getName());
        verify(repository).flush();
    }

    @Test
    void missingCategoryDoesNotDeleteAnything() {
        CategoryRepository repository = mock(CategoryRepository.class);
        when(repository.findById(42L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> new CategoryService(repository).delete(42));
        verify(repository, never()).delete(org.mockito.ArgumentMatchers.any());
        verify(repository, never()).flush();
    }
}
