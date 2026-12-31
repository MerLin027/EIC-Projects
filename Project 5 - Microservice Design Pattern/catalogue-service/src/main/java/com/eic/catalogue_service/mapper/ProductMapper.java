package com.eic.catalogue_service.mapper;

import com.eic.catalogue_service.dto.ProductRequest;
import com.eic.catalogue_service.dto.ProductResponse;
import com.eic.catalogue_service.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * Converts between product DTOs and entities. MapStruct generates the implementation at compile time.
 * <p>
 * The category is ignored when mapping requests, because they only carry its id;
 * {@link com.eic.catalogue_service.service.ProductService} looks it up and sets it.
 */
@Mapper(componentModel = "spring")
public interface ProductMapper
{
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    Product toEntity(ProductRequest request);
    //
    ProductResponse toResponse(Product product);
    //
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category",  ignore = true)
    Product updateEntity(ProductRequest updatedProduct, @MappingTarget Product product);
}
