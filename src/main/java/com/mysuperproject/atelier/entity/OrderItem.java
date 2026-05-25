package com.mysuperproject.atelier.entity;

import java.math.BigDecimal;

public class OrderItem {
    private Integer id;
    private Integer orderId;
    private Integer serviceId;
    private Integer quantity;
    private BigDecimal price;

    public OrderItem() {}

    public OrderItem(Integer id, Integer orderId, Integer serviceId, Integer quantity, BigDecimal price) {
        this.id = id;
        this.orderId = orderId;
        this.serviceId = serviceId;
        this.quantity = quantity;
        this.price = price;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOrderId() { return orderId; }
    public void setOrderId(Integer orderId) { this.orderId = orderId; }
    public Integer getServiceId() { return serviceId; }
    public void setServiceId(Integer serviceId) { this.serviceId = serviceId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public static OrderItemBuilder builder() { return new OrderItemBuilder(); }

    public static class OrderItemBuilder {
        private OrderItem obj = new OrderItem();
        public OrderItemBuilder id(Integer id) { obj.setId(id); return this; }
        public OrderItemBuilder orderId(Integer orderId) { obj.setOrderId(orderId); return this; }
        public OrderItemBuilder serviceId(Integer serviceId) { obj.setServiceId(serviceId); return this; }
        public OrderItemBuilder quantity(Integer quantity) { obj.setQuantity(quantity); return this; }
        public OrderItemBuilder price(BigDecimal price) { obj.setPrice(price); return this; }
        public OrderItem build() { return obj; }
    }
}
