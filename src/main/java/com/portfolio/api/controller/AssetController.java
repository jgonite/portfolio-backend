package com.portfolio.api.controller;

import com.portfolio.api.dto.AssetDTO;
import com.portfolio.api.entity.Asset;
import com.portfolio.api.repository.AssetRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetRepository assetRepository;

    public AssetController(AssetRepository assetRepository) {
        this.assetRepository = assetRepository;
    }

    @GetMapping
    public ResponseEntity<List<AssetDTO>> getAllAssets() {
        List<AssetDTO> assets = assetRepository.findAll().stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
        return ResponseEntity.ok(assets);
    }

    @GetMapping("/{ticker}")
    public ResponseEntity<AssetDTO> getAsset(@PathVariable String ticker) {
        Asset asset = assetRepository.findByTicker(ticker)
                .orElseThrow(() -> new RuntimeException("Asset not found: " + ticker));
        return ResponseEntity.ok(mapToDTO(asset));
    }

    private AssetDTO mapToDTO(Asset asset) {
        return new AssetDTO(asset.getId(), asset.getTicker(), asset.getName(), asset.getAssetType());
    }
}
