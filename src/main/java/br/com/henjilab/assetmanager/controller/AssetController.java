package br.com.henjilab.assetmanager.controller;

import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.service.AssetService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/assets")
public class AssetController {
    private final AssetService service;

    public AssetController(AssetService service) {
        this.service = service;
    }

    @Operation(summary = "Create a new asset")
    @PostMapping
    public AssetResponse create(@RequestBody @Valid AssetRequest request) {
        return service.create(request);
    }

    @Operation(summary = "List all assets")
    @GetMapping
    public List<AssetResponse> list() {
        return service.list();
    }

    @Operation(summary = "Find an asset by id")
    @GetMapping("/{id}")
    public AssetResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @Operation(summary = "Update an asset (partial)")
    @PatchMapping("/{id}")
    public AssetResponse update(@PathVariable Long id, @RequestBody @Valid AssetUpdateRequest request) {
        return service.update(id, request);
    }

    @Operation(summary = "Delete an asset")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
