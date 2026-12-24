package com.eic.catalogue_service.mapper;

import com.eic.catalogue_service.dto.CategoryRequest;
import com.eic.catalogue_service.dto.CategoryResponse;
import com.eic.catalogue_service.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategoryMapper
{
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category toEntity(CategoryRequest request);
    //
    CategoryResponse toResponse(Category category);
    //
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "products", ignore = true)
    Category updateEntity(CategoryRequest request, @MappingTarget Category category);
}
