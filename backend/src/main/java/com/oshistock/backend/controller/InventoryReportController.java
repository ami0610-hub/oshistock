
package com.oshistock.backend.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import com.oshistock.backend.model.StoreInventoryReportRequest;
import com.oshistock.backend.model.InventoryReportItemRequest;
import com.oshistock.backend.model.Store;
import com.oshistock.backend.model.InventoryReportResponse;
import com.oshistock.backend.service.StoreService;
import com.oshistock.backend.model.InventoryReport;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/api")
public class InventoryReportController {

	private final StoreService storeService;

	public InventoryReportController(StoreService storeService) {
	    this.storeService = storeService;
	}

	private final List<InventoryReport> reports = new ArrayList<>(List.of(
		    new InventoryReport(1, 1, 1, "IN_STOCK",
		        LocalDateTime.of(2025, 1, 15, 10, 0)),
		    new InventoryReport(2, 1, 2, "SOLD_OUT",
		        LocalDateTime.of(2025, 1, 16, 12, 0)),
		    new InventoryReport(3, 2, 1, "UNKNOWN",
		        LocalDateTime.of(2025, 1, 17, 14, 0)),
		    new InventoryReport(4, 3, 3, "IN_STOCK",
		        LocalDateTime.of(2025, 1, 18, 16, 0))
		));
	
	private long nextReportId = 5;
	
	@GetMapping("/cds/{cdId}/reports")
	public List<InventoryReportResponse> getReportsByCdId(@PathVariable long cdId) {

	    List<InventoryReportResponse> result = new ArrayList<>();

	    for (InventoryReport report : reports) {

	        if (report.getCdId() == cdId) {

	        	Store store = storeService.getStoreById(report.getStoreId());

	        	if (store != null) {
	        	    InventoryReportResponse response = new InventoryReportResponse(
	        	        report.getReportId(),
	        	        report.getCdId(),
	        	        report.getStoreId(),
	        	        store.getName(),
	        	        store.getRegion(),
	        	        store.getAddress(),
	        	        report.getStockStatus(),
	        	        report.getReportedAt()
	        	    );

	        	    result.add(response);
	        	}
	        }
	    }

	    return result;
	}
	
	@PostMapping("/stores/{storeId}/reports")
	public List<InventoryReportResponse> submitReports(
	        @PathVariable long storeId,
	        @RequestBody StoreInventoryReportRequest request) {

	    // Check whether the store exists
	    Store store = storeService.getStoreById(storeId);

	    if (store == null) {
	        throw new ResponseStatusException(
	            HttpStatus.NOT_FOUND, "Store not found"
	        );
	    }

	    // Check whether the request contains reports
	    if (request == null || request.getReports() == null
	            || request.getReports().isEmpty()) {
	        throw new ResponseStatusException(
	            HttpStatus.BAD_REQUEST, "No reports provided"
	        );
	    }

	    // Validate all reports before updating the list
	    for (InventoryReportItemRequest item : request.getReports()) {

	        if (item.getCdId() <= 0) {
	            throw new ResponseStatusException(
	                HttpStatus.BAD_REQUEST, "Invalid CD ID"
	            );
	        }

	        String status = item.getStockStatus();

	        if (!"IN_STOCK".equals(status)
	                && !"SOLD_OUT".equals(status)
	                && !"UNKNOWN".equals(status)) {
	            throw new ResponseStatusException(
	                HttpStatus.BAD_REQUEST, "Invalid stock status"
	            );
	        }
	    }

	    // Create or update reports
	    for (InventoryReportItemRequest item : request.getReports()) {

	        InventoryReport existingReport = null;

	        // Find an existing report for the same store and CD
	        for (InventoryReport report : reports) {
	            if (report.getStoreId() == storeId
	                    && report.getCdId() == item.getCdId()) {
	                existingReport = report;
	                break;
	            }
	        }

	        if (existingReport != null) {
	            // Update the existing report
	            existingReport.setStockStatus(item.getStockStatus());
	            existingReport.setReportedAt(LocalDateTime.now());

	        } else {
	            // Create a new report
	            InventoryReport newReport = new InventoryReport(
	                nextReportId++,
	                item.getCdId(),
	                storeId,
	                item.getStockStatus(),
	                LocalDateTime.now()
	            );

	            reports.add(newReport);
	        }
	    }

	    // Return the updated reports for this store
	    List<InventoryReportResponse> result = new ArrayList<>();

	    for (InventoryReport report : reports) {
	        if (report.getStoreId() == storeId) {
	            InventoryReportResponse response = new InventoryReportResponse(
	                report.getReportId(),
	                report.getCdId(),
	                report.getStoreId(),
	                store.getName(),
	                store.getRegion(),
	                store.getAddress(),
	                report.getStockStatus(),
	                report.getReportedAt()
	            );

	            result.add(response);
	        }
	    }

	    return result;
	}
}
