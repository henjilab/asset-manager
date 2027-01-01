package br.com.henjilab.assetmanager.repository;

import br.com.henjilab.assetmanager.domain.AssetHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AssetHistoryRepository extends JpaRepository<AssetHistory, Long> {
    Page<AssetHistory> findByAssetIdOrderByChangedAtDesc(Long assetId, Pageable pageable);
}