package com.mysuperproject.atelier.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private Integer id;
    private Integer clientId;
    private Integer assignedMasterId;
    private LocalDateTime orderDate;
    private String status;
    private BigDecimal totalPrice;
    private String notes;

    public Order() {}

    public Order(Integer id, Integer clientId, Integer assignedMasterId, LocalDateTime orderDate, String status, BigDecimal totalPrice, String notes) {
        this.id = id;
        this.clientId = clientId;
        this.assignedMasterId = assignedMasterId;
        this.orderDate = orderDate;
        this.status = status;
        this.totalPrice = totalPrice;
        this.notes = notes;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClientId() { return clientId; }
    public void setClientId(Integer clientId) { this.clientId = clientId; }
    public Integer getAssignedMasterId() { return assignedMasterId; }
    public void setAssignedMasterId(Integer assignedMasterId) { this.assignedMasterId = assignedMasterId; }
    public LocalDateTime getOrderDate() { return orderDate; }
    public void setOrderDate(LocalDateTime orderDate) { this.orderDate = orderDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    // Р”Р»СЏ СЃСѓРјС–СЃРЅРѕСЃС‚С– Р·С– СЃС‚Р°СЂРёРј РєРѕРґРѕРј:
    public Integer getEmployeeId() { return assignedMasterId; }
    public void setEmployeeId(Integer employeeId) { this.assignedMasterId = employeeId; }

    public static OrderBuilder builder() { return new OrderBuilder(); }

    public static class OrderBuilder {
        private Order obj = new Order();
        public OrderBuilder id(Integer id) { obj.setId(id); return this; }
        public OrderBuilder clientId(Integer clientId) { obj.setClientId(clientId); return this; }
        public OrderBuilder assignedMasterId(Integer assignedMasterId) { obj.setAssignedMasterId(assignedMasterId); return this; }
        public OrderBuilder employeeId(Integer employeeId) { obj.setAssignedMasterId(employeeId); return this; }
        public OrderBuilder orderDate(LocalDateTime orderDate) { obj.setOrderDate(orderDate); return this; }
        public OrderBuilder status(String status) { obj.setStatus(status); return this; }
        public OrderBuilder totalPrice(BigDecimal totalPrice) { obj.setTotalPrice(totalPrice); return this; }
        public OrderBuilder notes(String notes) { obj.setNotes(notes); return this; }
        public Order build() { return obj; }
    }
}
