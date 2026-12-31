package com.eic.catalogue_service.service;

import com.eic.catalogue_service.dto.CategoryRequest;
import com.eic.catalogue_service.dto.CategoryResponse;
import com.eic.catalogue_service.entity.Category;
import com.eic.catalogue_service.exception.DuplicateResourceException;
import com.eic.catalogue_service.mapper.CategoryMapper;
import com.eic.catalogue_service.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Business logic for categories. Names must be unique.
 */
@Service
@RequiredArgsConstructor
public class CategoryService
{
    private final CategoryRepository repository;
    private final CategoryMapper mapper;
    //
    @Transactional
    public CategoryResponse create(CategoryRequest request)
    {
        if(repository.existsByName(request.name()))
            throw new DuplicateResourceException("Category " + request.name() + " already exists");
        Category category = mapper.toEntity(request);
        return mapper.toResponse(repository.save(category));
    }
    //
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAll()
    {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }
}
