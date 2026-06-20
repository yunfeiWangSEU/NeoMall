package com.minimall.api.service;

import com.minimall.api.common.ApiException;
import com.minimall.api.domain.Category;
import com.minimall.api.dto.CatalogDtos.AdminCategoryRequest;
import com.minimall.api.dto.CatalogDtos.CategoryResponse;
import com.minimall.api.repository.CategoryRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CategoryService {
  private final CategoryRepository categoryRepository;
  private final CatalogMapper mapper;

  public CategoryService(CategoryRepository categoryRepository, CatalogMapper mapper) {
    this.categoryRepository = categoryRepository;
    this.mapper = mapper;
  }

  @Transactional(readOnly = true)
  public List<CategoryResponse> list() {
    return categoryRepository.findAllByOrderBySortOrderAscIdAsc().stream().map(mapper::category).toList();
  }

  @Transactional
  public CategoryResponse create(AdminCategoryRequest request) {
    if (categoryRepository.existsBySlug(request.slug())) {
      throw new ApiException(HttpStatus.CONFLICT, "Category slug already exists");
    }
    Category category = new Category();
    apply(category, request);
    return mapper.category(categoryRepository.save(category));
  }

  @Transactional
  public CategoryResponse update(Long id, AdminCategoryRequest request) {
    Category category = requireCategory(id);
    apply(category, request);
    return mapper.category(categoryRepository.save(category));
  }

  @Transactional
  public void delete(Long id) {
    categoryRepository.delete(requireCategory(id));
  }

  private Category requireCategory(Long id) {
    return categoryRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Category not found"));
  }

  private void apply(Category category, AdminCategoryRequest request) {
    category.setName(request.name());
    category.setSlug(request.slug());
    category.setSortOrder(request.sortOrder());
  }
}

