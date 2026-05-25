package com.mysuperproject.atelier.entity;

import java.math.BigDecimal;

public class Material {
    private Integer id;
    private String materialName;
    private String unit;
    private BigDecimal pricePerUnit;
    private BigDecimal stockQuantity;

    public Material() {}

    public Material(Integer id, String materialName, String unit, BigDecimal pricePerUnit, BigDecimal stockQuantity) {
        this.id = id;
        this.materialName = materialName;
        this.unit = unit;
        this.pricePerUnit = pricePerUnit;
        this.stockQuantity = stockQuantity;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getMaterialName() { return materialName; }
    public void setMaterialName(String materialName) { this.materialName = materialName; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public BigDecimal getPricePerUnit() { return pricePerUnit; }
    public void setPricePerUnit(BigDecimal pricePerUnit) { this.pricePerUnit = pricePerUnit; }
    public BigDecimal getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(BigDecimal stockQuantity) { this.stockQuantity = stockQuantity; }

    public static MaterialBuilder builder() { return new MaterialBuilder(); }

    public static class MaterialBuilder {
        private Material material = new Material();
        public MaterialBuilder id(Integer id) { material.setId(id); return this; }
        public MaterialBuilder materialName(String materialName) { material.setMaterialName(materialName); return this; }
        public MaterialBuilder unit(String unit) { material.setUnit(unit); return this; }
        public MaterialBuilder pricePerUnit(BigDecimal pricePerUnit) { material.setPricePerUnit(pricePerUnit); return this; }
        public MaterialBuilder stockQuantity(BigDecimal stockQuantity) { material.setStockQuantity(stockQuantity); return this; }
        public Material build() { return material; }
    }

    @Override
    public String toString() {
        return materialName + " (Р—Р°Р»РёС€РѕРє: " + stockQuantity + " " + unit + ")";
    }
}
