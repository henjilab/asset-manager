package br.com.henjilab.assetmanager.service;

import br.com.henjilab.assetmanager.Asset;
import br.com.henjilab.assetmanager.dto.AssetRequest;
import br.com.henjilab.assetmanager.dto.AssetResponse;
import br.com.henjilab.assetmanager.dto.AssetUpdateRequest;
import br.com.henjilab.assetmanager.exception.AssetNotFoundException;
import br.com.henjilab.assetmanager.repository.AssetRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AssetServiceTest {

    @Mock
    private AssetRepository repository;

    @InjectMocks
    private AssetService service;

    @Test
    void findByIdShoulThrowWhenAssetDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(AssetNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void createShouldReturnAssetResponseWithSavedData() {
        AssetRequest request = new AssetRequest("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user");
        Asset saved = new Asset("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user");

        when(repository.save(any(Asset.class))).thenReturn(saved);

        AssetResponse response = service.create(request);
        assertEquals("077990", response.assetTag());
        assertEquals("Notebook", response.category());
        assertEquals("owner.user", response.owner());
    }

    @Test
    void updateShouldChangeOnlyProvidedFields() {
        Asset existing = new Asset("077990", "Notebook", "Dell", "Pro 16", "TI", "owner.user");
        AssetUpdateRequest request = new AssetUpdateRequest(null, null, null, null, "Financeiro", null);

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Asset.class))).thenReturn(existing);

        AssetResponse response = service.update(1L, request);

        assertEquals("Financeiro", response.location());
        assertEquals("Notebook", response.category());
        assertEquals("owner.user", response.owner());
    }
}
