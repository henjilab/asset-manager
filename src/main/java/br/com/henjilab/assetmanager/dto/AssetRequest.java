package br.com.henjilab.assetmanager.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AssetRequest(
        @NotBlank(message = "assetTag is required")
        @Pattern(regexp = "\\d{6}", message = "assetTag must have exactly 6 digits")
        String assetTag,
        @NotBlank(message = "category is required")
        @Size(max = 255, message = "category must have at most 255 characters")
        String category,
        @NotBlank(message = "brand is required")
        @Size(max = 255, message = "brand must have at most 255 characters")
        String brand,
        @NotBlank(message = "model is required")
        @Size(max = 255, message = "model must have at most 255 characters")
        String model,
        @NotBlank(message = "location is required")
        @Size(max = 255, message = "location must have at most 255 characters")
        String location,
        @NotBlank(message = "owner is required")
        @Size(max = 255, message = "owner must have at most 255 characters")
        String owner,
        @Size(max = 1000, message = "notes must have at most 1000 characters")
        String notes
) {
}
