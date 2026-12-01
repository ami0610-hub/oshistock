package com.oshistock.backend.model;

public class Store {

    private long storeId;
    private String name;
    private String region;
    private String address;
    
    public Store() {
    }
    
	public Store(long storeId, String name, String region, String address) {
		this.storeId = storeId;
		this.name = name;
		this.region = region;
		this.address = address;
	}
	public long getStoreId() {
		return storeId;
	}
	public void setStoreId(long storeId) {
		this.storeId = storeId;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getRegion() {
		return region;
	}
	public void setRegion(String region) {
		this.region = region;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}

    
}