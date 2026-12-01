package com.oshistock.backend.model;

import java.util.List;

public class StoreInventoryReportRequest {

    private List<InventoryReportItemRequest> reports;

    public StoreInventoryReportRequest() {
    }

    public List<InventoryReportItemRequest> getReports() {
        return reports;
    }

    public void setReports(List<InventoryReportItemRequest> reports) {
        this.reports = reports;
    }
}