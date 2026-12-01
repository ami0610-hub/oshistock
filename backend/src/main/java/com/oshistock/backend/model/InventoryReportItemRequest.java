package com.oshistock.backend.model;

public class InventoryReportItemRequest {

    private long cdId;
    private String stockStatus;

    public InventoryReportItemRequest() {
    }

    public long getCdId() {
        return cdId;
    }

    public void setCdId(long cdId) {
        this.cdId = cdId;
    }

    public String getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }
}