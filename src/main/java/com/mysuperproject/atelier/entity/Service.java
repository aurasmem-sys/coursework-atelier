package com.mysuperproject.atelier.entity;

import java.math.BigDecimal;

public class Service {
    private Integer id;
    private String serviceName;
    private String description;
    private BigDecimal basePrice;

    public Service() {}

    public Service(Integer id, String serviceName, String description, BigDecimal basePrice) {
        this.id = id;
        this.serviceName = serviceName;
        this.description = description;
        this.basePrice = basePrice;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getServiceName() { return serviceName; }
    public void setServiceName(String serviceName) { this.serviceName = serviceName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public BigDecimal getBasePrice() { return basePrice; }
    public void setBasePrice(BigDecimal basePrice) { this.basePrice = basePrice; }

    public static ServiceBuilder builder() { return new ServiceBuilder(); }

    public static class ServiceBuilder {
        private Service obj = new Service();
        public ServiceBuilder id(Integer id) { obj.setId(id); return this; }
        public ServiceBuilder serviceName(String serviceName) { obj.setServiceName(serviceName); return this; }
        public ServiceBuilder description(String description) { obj.setDescription(description); return this; }
        public ServiceBuilder basePrice(BigDecimal basePrice) { obj.setBasePrice(basePrice); return this; }
        public Service build() { return obj; }
    }
}
