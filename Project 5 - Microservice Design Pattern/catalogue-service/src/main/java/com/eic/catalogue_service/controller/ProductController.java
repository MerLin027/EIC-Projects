package com.eic.catalogue_service.controller;

import com.eic.catalogue_service.dto.ProductFilterRequest;
import com.eic.catalogue_service.dto.ProductRequest;
import com.eic.catalogue_service.dto.ProductResponse;
import com.eic.catalogue_service.dto.ProductSearchRequest;
import com.eic.catalogue_service.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST endpoints for managing, searching and filtering products. Only admins can create, update or delete.
 * <p>
 * All business rules live in {@link ProductService}; this class only maps HTTP to service calls.
 * List endpoints return 3 products per page sorted by id; override with {@code ?page=&size=&sort=}.
 */
@RestController
@RequestMapping(value = "/products", version = "1")
@RequiredArgsConstructor
@Tag(name = "Products")
@SecurityRequirement(name = "OpenApiConfig")
public class ProductController
{
    private final ProductService service;
    // POST /products
    @PostMapping
    @Operation(summary = "Creates products")
    ResponseEntity <ProductResponse> createProduct(@Valid @RequestBody ProductRequest request)
    {
        ProductResponse response = service.create(request);
        return  ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    // GET /products
    @GetMapping
    @Operation(summary = "Retrieves all products")
    ResponseEntity <PagedModel<ProductResponse>> getAllProducts(@PageableDefault(size = 3, sort = "id")
                                                                Pageable pageable)
    {
        return ResponseEntity.ok().body(new PagedModel<>(service.findAll(pageable)));
    }
    // GET /products/{id}
    @GetMapping("/{id}")
    @Operation(summary = "Retrieves a product using its ID")
    ResponseEntity <ProductResponse> getProductById(@PathVariable Long id)
    {
        ProductResponse response = service.findById(id);
        return  ResponseEntity.ok(response);
    }
    // DELETE /products/{id}
    @DeleteMapping("/{id}")
    @Operation(summary = "Deletes a product using its ID")
    ResponseEntity <Void> deleteProductById(@PathVariable Long id)
    {
        service.deleteById(id);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).body(null);
    }
    // PUT /products/{id}
    @PutMapping("/{id}")
    @Operation(summary = "Updates an existing product")
    ResponseEntity <ProductResponse> updateProductById(@PathVariable Long id, @Valid @RequestBody ProductRequest request)
    {
        ProductResponse response = service.updateById(id, request);
        return   ResponseEntity.ok().body(response);
    }
    // GET /products/search?name=phone
    @GetMapping("/search")
    @Operation(summary = "Searches products by name")
    public ResponseEntity <PagedModel<ProductResponse>> searchProducts(@Valid @ParameterObject ProductSearchRequest request,
                                                                       @PageableDefault(size = 3, sort = "id") Pageable pageable)
    {
        return ResponseEntity.ok(new PagedModel<>(service.search(request.name(), pageable)));
    }
    // GET /products/filter?categoryId=1&minPrice=100&maxPrice=500
    @GetMapping("/filter")
    @Operation(summary = "Filters products by category and/or price range")
    public ResponseEntity <PagedModel<ProductResponse>> filterProducts(@Valid @ParameterObject ProductFilterRequest filter,
                                                                       @PageableDefault(size = 3, sort = "id") Pageable pageable)
    {
        return ResponseEntity.ok(new PagedModel<>(
                service.filter(filter.categoryId(), filter.minPrice(), filter.maxPrice(), pageable)));
    }
}
