package com.eic.catalogue_service.service;

import com.eic.catalogue_service.dto.ProductRequest;
import com.eic.catalogue_service.dto.ProductResponse;
import com.eic.catalogue_service.entity.Category;
import com.eic.catalogue_service.entity.Product;
import com.eic.catalogue_service.exception.InvalidRequestException;
import com.eic.catalogue_service.exception.ResourceNotFoundException;
import com.eic.catalogue_service.mapper.ProductMapper;
import com.eic.catalogue_service.repository.CategoryRepository;
import com.eic.catalogue_service.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

/**
 * Business logic for products: create, read, update, delete, search and filter.
 */
@Service
@RequiredArgsConstructor
public class ProductService
{
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper mapper;
    //
    /**
     * Creates a product in an existing category.
     *
     * @throws ResourceNotFoundException if the category doesn't exist
     */
    @Transactional
    public ProductResponse create(ProductRequest request) throws ResourceNotFoundException
    {
        Category category = findCategoryById(request.categoryId());
        Product product = mapper.toEntity(request);
        product.setCategory(category);
        return  mapper.toResponse(productRepository.save(product));
    }
    //
    @Transactional(readOnly = true)
    public Page <ProductResponse> findAll(Pageable pageable)
    {
        return productRepository.findAll(pageable).map(mapper::toResponse);
    }
    //
    @Transactional(readOnly = true)
    public ProductResponse findById(Long id) throws ResourceNotFoundException
    {
        Product product = productRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Product with id "+id+" not found"));
        return mapper.toResponse(product);
    }
    //
    public void deleteById(Long id) throws ResourceNotFoundException
    {
        if(!productRepository.existsById(id))
            throw new ResourceNotFoundException("Product with id "+id+" not found");
        productRepository.deleteById(id);
    }
    //
    /**
     * Replaces all of a product's details, including its category, with the values in the request.
     *
     * @throws ResourceNotFoundException if the product or the category doesn't exist
     */
    @Transactional
    public ProductResponse updateById(Long id, ProductRequest request) throws ResourceNotFoundException
    {
        Product product = productRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Product with id "+id+" not found"));
        Category category = findCategoryById(request.categoryId());
        product = mapper.updateEntity(request, product);
        product.setCategory(category);
        return mapper.toResponse(productRepository.save(product));
    }
    private Category findCategoryById(Long id) throws ResourceNotFoundException
    {
        return categoryRepository.findById(id).orElseThrow(() ->
                new ResourceNotFoundException("Category with id "+id+" not found"));
    }
    //
    /**
     * Finds products whose name contains the given text, ignoring case.
     */
    @Transactional(readOnly = true)
    public Page <ProductResponse> search(String name, Pageable pageable)
    {
        return productRepository.findByNameContainingIgnoreCase(name, pageable)
                .map(mapper::toResponse);
    }
    //
    /**
     * Finds products by category and/or price range. Any filter left null is ignored.
     *
     * @throws InvalidRequestException if {@code minPrice} is greater than {@code maxPrice}
     */
    @Transactional(readOnly = true)
    public Page <ProductResponse> filter(Long categoryId, BigDecimal minPrice, BigDecimal maxPrice,
                                         Pageable pageable) throws InvalidRequestException
    {
        if(minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0)
            throw new InvalidRequestException("minPrice cannot be greater than maxPrice");
        return productRepository.filterProducts(categoryId, minPrice, maxPrice, pageable)
                .map(mapper::toResponse);
    }
}