package br.com.henjilab.assetmanager.exception;

public class AssetNotFoundException extends RuntimeException {
    public AssetNotFoundException(Long id) {
        super("Asset not found: id " + id);
    }
}
