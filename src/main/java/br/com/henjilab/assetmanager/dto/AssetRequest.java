package br.com.henjilab.assetmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record AssetRequest(
        @NotBlank(message = "assetTag is required")
        @Pattern(regexp = "\\d{6}", message = "assetTag must have exactly 6 digits")
        String assetTag,

        @NotBlank(message = "category is required")
        String category,

        @NotBlank(message = "brand is required")
        String brand,

        @NotBlank(message = "model is required")
        String model,

        @NotBlank(message = "location is required")
        String location,

        @NotBlank(message = "owner is required")
        String owner,

        String notes
) {
}
