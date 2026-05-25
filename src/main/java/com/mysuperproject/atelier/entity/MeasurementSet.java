package com.mysuperproject.atelier.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class MeasurementSet {
    private Integer id;
    private Integer clientId;
    private LocalDateTime measurementDate;
    private BigDecimal height;
    private BigDecimal chest;
    private BigDecimal waist;
    private BigDecimal hips;
    private String notes;

    public MeasurementSet() {}

    public MeasurementSet(Integer id, Integer clientId, LocalDateTime measurementDate, BigDecimal height, BigDecimal chest, BigDecimal waist, BigDecimal hips, String notes) {
        this.id = id;
        this.clientId = clientId;
        this.measurementDate = measurementDate;
        this.height = height;
        this.chest = chest;
        this.waist = waist;
        this.hips = hips;
        this.notes = notes;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getClientId() { return clientId; }
    public void setClientId(Integer clientId) { this.clientId = clientId; }
    public LocalDateTime getMeasurementDate() { return measurementDate; }
    public void setMeasurementDate(LocalDateTime measurementDate) { this.measurementDate = measurementDate; }
    public BigDecimal getHeight() { return height; }
    public void setHeight(BigDecimal height) { this.height = height; }
    public BigDecimal getChest() { return chest; }
    public void setChest(BigDecimal chest) { this.chest = chest; }
    public BigDecimal getWaist() { return waist; }
    public void setWaist(BigDecimal waist) { this.waist = waist; }
    public BigDecimal getHips() { return hips; }
    public void setHips(BigDecimal hips) { this.hips = hips; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public static MeasurementSetBuilder builder() { return new MeasurementSetBuilder(); }

    public static class MeasurementSetBuilder {
        private MeasurementSet obj = new MeasurementSet();
        public MeasurementSetBuilder id(Integer id) { obj.setId(id); return this; }
        public MeasurementSetBuilder clientId(Integer clientId) { obj.setClientId(clientId); return this; }
        public MeasurementSetBuilder measurementDate(LocalDateTime measurementDate) { obj.setMeasurementDate(measurementDate); return this; }
        public MeasurementSetBuilder height(BigDecimal height) { obj.setHeight(height); return this; }
        public MeasurementSetBuilder chest(BigDecimal chest) { obj.setChest(chest); return this; }
        public MeasurementSetBuilder waist(BigDecimal waist) { obj.setWaist(waist); return this; }
        public MeasurementSetBuilder hips(BigDecimal hips) { obj.setHips(hips); return this; }
        public MeasurementSetBuilder notes(String notes) { obj.setNotes(notes); return this; }
        public MeasurementSet build() { return obj; }
    }
}
