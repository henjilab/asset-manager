package br.com.henjilab.assetmanager.controller;

import br.com.henjilab.assetmanager.dto.AssetHistoryResponse;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.service.AssetService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/assets")
public class AssetController {
    private final AssetService service;

    public AssetController(AssetService service) {
        this.service = service;
    }

    @Operation(summary = "Create a new asset")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssetResponse create(@RequestBody @Valid AssetRequest request) {
        return service.create(request);
    }

    @Operation(summary = "List assets with pagination and filters")
    @GetMapping
    public PagedModel<AssetResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String location,
            @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return new PagedModel<>(service.list(category, location, pageable));
    }

    @GetMapping("/{id}/history")
    public PagedModel<AssetHistoryResponse> history(
            @PathVariable Long id,
            @PageableDefault(size = 20) Pageable pageable) {
        return new PagedModel<>(service.history(id, pageable));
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
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
