package br.com.henjilab.assetmanager.dto;

import br.com.henjilab.assetmanager.Asset;

public record AssetResponse(
        Long id,
        String assetTag,
        String category,
        String brand,
        String model,
        String location,
        String owner,
        String notes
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
                asset.getNotes()
        );

    }
}
