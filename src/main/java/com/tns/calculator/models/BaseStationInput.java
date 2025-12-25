package com.tns.calculator.models;

public class BaseStationInput {
    private District district;
    private BaseStationType stationType;
    private Double customArea;
    private Double customRadius;
    private BuildingDensity customDensity;

    public District getDistrict() {
        return district;
    }

    public void setDistrict(District district) {
        this.district = district;
    }

    public BaseStationType getStationType() {
        return stationType;
    }

    public void setStationType(BaseStationType stationType) {
        this.stationType = stationType;
    }

    public Double getCustomArea() {
        return customArea;
    }

    public void setCustomArea(Double customArea) {
        this.customArea = customArea;
        this.customRadius = null;
    }

    public Double getCustomRadius() {
        return customRadius;
    }

    public void setCustomRadius(Double customRadius) {
        this.customRadius = customRadius;
        if (customRadius != null) {
            this.customArea = Math.PI * customRadius * customRadius;
        }
    }

    public BuildingDensity getDensity() {
        if (customDensity != null) {
            return customDensity;
        }
        if (district != null) {
            return district.getDensity();
        }
        return BuildingDensity.MEDIUM;
    }

    public void setCustomDensity(BuildingDensity customDensity) {
        this.customDensity = customDensity;
    }

    public double getServiceArea() {
        if (customArea != null) {
            return customArea;
        }
        if (district != null) {
            return district.getArea();
        }
        if (customRadius != null) {
            return Math.PI * customRadius * customRadius;
        }
        throw new IllegalStateException("Не определена зона обслуживания");
    }

    public void validate() {
        if (stationType == null) {
            throw new IllegalArgumentException("Не выбран тип базовой станции");
        }
        if (district == null && customArea == null && customRadius == null) {
            throw new IllegalArgumentException("Не определена зона обслуживания");
        }
    }
}