package br.com.henjilab.assetmanager.controller;

import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.service.AssetService;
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

    @PostMapping
    public AssetResponse create(@RequestBody @Valid AssetRequest request) {
        return service.create(request);
    }

    @GetMapping
    public List<AssetResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public AssetResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}")
    public AssetResponse update(@PathVariable Long id, @RequestBody @Valid AssetUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
