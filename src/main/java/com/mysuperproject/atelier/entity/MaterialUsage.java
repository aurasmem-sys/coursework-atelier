package com.mysuperproject.atelier.entity;

import java.math.BigDecimal;

public class MaterialUsage {
    private Integer id;
    private Integer orderId;
    private Integer materialId;
    private BigDecimal quantityUsed;

    public MaterialUsage() {}

    public MaterialUsage(Integer id, Integer orderId, Integer materialId, BigDecimal quantityUsed) {
        this.id = id;
        this.orderId = orderId;
        this.materialId = materialId;
        this.quantityUsed = quantityUsed;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getMaterialId() { return materialId; }
    public void setMaterialId(Integer materialId) { this.materialId = materialId; }
    public BigDecimal getQuantityUsed() { return quantityUsed; }
    public void setQuantityUsed(BigDecimal quantityUsed) { this.quantityUsed = quantityUsed; }

    public static MaterialUsageBuilder builder() { return new MaterialUsageBuilder(); }

    public static class MaterialUsageBuilder {
        private MaterialUsage obj = new MaterialUsage();
        public MaterialUsageBuilder id(Integer id) { obj.setId(id); return this; }
        public MaterialUsageBuilder orderId(Integer orderId) { obj.setOrderId(orderId); return this; }
        public MaterialUsageBuilder materialId(Integer materialId) { obj.setMaterialId(materialId); return this; }
        public MaterialUsageBuilder quantityUsed(BigDecimal quantityUsed) { obj.setQuantityUsed(quantityUsed); return this; }
        public MaterialUsage build() { return obj; }
    }
}
