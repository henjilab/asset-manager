package br.com.henjilab.assetmanager.dto;

import br.com.henjilab.assetmanager.domain.Asset;

import java.time.Instant;

public record AssetResponse(
        Long id,
        String assetTag,
        String category,
        String brand,
        String model,
        String location,
        String owner,
        String notes,
        Instant createdAt,
        Instant updatedAt,
        String createdBy,
        String updatedBy
) {
    public static AssetResponse from(Asset asset) {
        return new AssetResponse(
                asset.getId(),
                asset.getAssetTag(),
                asset.getCategory(),
                asset.getBrand(),
                asset.getModel(),
                asset.getLocation(),
                asset.getOwner(),
                asset.getNotes(),
                asset.getCreatedAt(),
                asset.getUpdatedAt(),
                asset.getCreatedBy(),
                asset.getUpdatedBy()
        );

    }
}
