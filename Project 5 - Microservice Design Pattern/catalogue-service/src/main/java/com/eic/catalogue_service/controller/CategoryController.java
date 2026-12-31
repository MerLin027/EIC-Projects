package com.eic.catalogue_service.controller;

import com.eic.catalogue_service.dto.CategoryRequest;
import com.eic.catalogue_service.dto.CategoryResponse;
import com.eic.catalogue_service.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for creating and listing categories. Creating one is limited to admins.
 */
@RestController
@RequestMapping(value = "/categories", version = "1")
@RequiredArgsConstructor
@Tag(name = "Categories")
@SecurityRequirement(name = "OpenApiConfig")
public class CategoryController
{
    private final CategoryService service;
    // POST /categories
    @PostMapping
    @Operation(summary = "Creates a category")
    ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request)
    {
        CategoryResponse response = service.create(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    // GET /categories
    @GetMapping
    @Operation(summary = "Retrieves all categories")
    ResponseEntity <List<CategoryResponse>> getAllCategories()
    {
        return ResponseEntity.ok(service.findAll());
    }
}