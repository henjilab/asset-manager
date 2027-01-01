package br.com.henjilab.assetmanager.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AssetUpdateRequest(
        @Pattern(regexp = "\\d{6}", message = "assetTag must have exactly 6 digits")
        String assetTag,
        @Pattern(regexp = ".*\\S.*", message = "category must not be blank")
        String category,
        @Pattern(regexp = ".*\\S.*", message = "brand must not be blank")
        String brand,
        @Pattern(regexp = ".*\\S.*", message = "model must not be blank")
        String model,
        @Pattern(regexp = ".*\\S.*", message = "location must not be blank")
        String location,
        @Pattern(regexp = ".*\\S.*", message = "owner must not be blank")
        String owner,
        @Size(max = 1000, message = "notes must have at most 1000 characters")
        String notes
) {
}
