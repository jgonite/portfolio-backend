package com.portfolio.api.dto;

public class AssetDTO {
    private Long id;
    private String ticker;
    private String name;
    private String assetType;

    public AssetDTO() {}

    public AssetDTO(Long id, String ticker, String name, String assetType) {
        this.id = id;
        this.ticker = ticker;
        this.name = name;
        this.assetType = assetType;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTicker() { return ticker; }
    public void setTicker(String ticker) { this.ticker = ticker; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getAssetType() { return assetType; }
    public void setAssetType(String assetType) { this.assetType = assetType; }
}
