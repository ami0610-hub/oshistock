package com.oshistock.backend.model;

import java.time.LocalDateTime;

public class InventoryReportResponse {

    private long reportId;
    private long cdId;
    private long storeId;
    private String storeName;
    private String region;
    private String address;
    private String stockStatus;
    private LocalDateTime reportedAt;
    
    public InventoryReportResponse(
            long reportId,
            long cdId,
            long storeId,
            String storeName,
            String region,
            String address,
            String stockStatus,
            LocalDateTime reportedAt) {

        this.reportId = reportId;
        this.cdId = cdId;
        this.storeId = storeId;
        this.storeName = storeName;
        this.region = region;
        this.address = address;
        this.stockStatus = stockStatus;
        this.reportedAt = reportedAt;
    }

	public long getReportId() {
		return reportId;
	}

	public long getCdId() {
		return cdId;
	}

	public long getStoreId() {
		return storeId;
	}

	public String getStoreName() {
		return storeName;
	}

	public String getRegion() {
		return region;
	}

	public String getAddress() {
		return address;
	}

	public String getStockStatus() {
		return stockStatus;
	}

	public LocalDateTime getReportedAt() {
		return reportedAt;
	}

}