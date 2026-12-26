package br.com.henjilab.assetmanager.repository;

import br.com.henjilab.assetmanager.Asset;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetRepository extends JpaRepository<Asset, Long> {

}
