package br.com.henjilab.assetmanager.dto;

import jakarta.validation.constraints.Pattern;

public record AssetUpdateRequest(
        @Pattern(regexp = "\\d{6}", message = "assetTag must have exactly 6 digits")
        String assetTag,
        String category,
        String brand,
        String model,
        String location,
        String owner,
        String notes
) {
}
