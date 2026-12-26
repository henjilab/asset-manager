package br.com.henjilab.assetmanager.controller;

import br.com.henjilab.assetmanager.Asset;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.repository.AssetRepository;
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
    public Asset create(@RequestBody @Valid Asset asset) {
        return service.create(asset);
    }

    @GetMapping
    public List<Asset> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    public Asset findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PatchMapping("/{id}")
    public Asset update(@PathVariable Long id, @RequestBody Asset data) {
        return service.update(id, data);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
