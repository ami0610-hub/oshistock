package com.oshistock.backend.model;

import java.time.LocalDateTime;

public class InventoryReport {

	private long reportId;
	private long cdId;
	private long storeId;
	private String stockStatus;
	private LocalDateTime reportedAt;
	
	public InventoryReport() {
		
	}
	
	public InventoryReport(long reportId, long cdId, long storeId, String stockStatus, LocalDateTime reportedAt) {
		this.reportId = reportId;
		this.cdId = cdId;
		this.storeId = storeId;
		this.stockStatus = stockStatus;
		this.reportedAt = reportedAt;
	}

	public long getReportId() {
		return reportId;
	}

	public void setReportId(long reportId) {
		this.reportId = reportId;
	}

	public long getCdId() {
		return cdId;
	}

	public void setCdId(long cdId) {
		this.cdId = cdId;
	}

	public long getStoreId() {
		return storeId;
	}

	public void setStoreId(long storeId) {
		this.storeId = storeId;
	}

	public String getStockStatus() {
		return stockStatus;
	}

	public void setStockStatus(String stockStatus) {
		this.stockStatus = stockStatus;
	}

	public LocalDateTime getReportedAt() {
		return reportedAt;
	}

	public void setReportedAt(LocalDateTime reportedAt) {
		this.reportedAt = reportedAt;
	}
	
	
}
