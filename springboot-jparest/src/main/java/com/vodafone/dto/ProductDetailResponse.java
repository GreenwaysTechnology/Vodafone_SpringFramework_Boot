package com.vodafone.dto;

import com.vodafone.entity.ProductDetail;

/** A product detail together with the id and name of the product it belongs to. */
public record ProductDetailResponse(
        Long id,
        Long productId,
        String productName,
        String description,
        String manufacturer,
        Integer warrantyMonths) {

    public static ProductDetailResponse from(ProductDetail detail) {
        return new ProductDetailResponse(
                detail.getId(),
                detail.getProduct().getId(),
                detail.getProduct().getName(),
                detail.getDescription(),
                detail.getManufacturer(),
                detail.getWarrantyMonths());
    }
}
