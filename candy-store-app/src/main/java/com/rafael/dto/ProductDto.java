package com.rafael.dto;

public class ProductDto {
	private Long id;
	private String name;
	private String flavor;
	private String brand;
	private String type;
	private String measurement;
	private String packaging;
	private int packageSize;
	
	
	public ProductDto() {
		super();
	}

	public ProductDto(Long id, String name, String flavor, String brand, String type, String measurement, String packaging, int packcageSize) {
		super();
		this.id = id;
		this.name = name;
		this.flavor = flavor;
		this.brand = brand;
		this.type = type;
		this.measurement = measurement;
		this.packaging = packaging;
		this.packageSize = packcageSize;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getFlavor() {
		return flavor;
	}

	public void setFlavor(String flavor) {
		this.flavor = flavor;
	}

	public String getBrand() {
		return brand;
	}

	public void setBrand(String brand) {
		this.brand = brand;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getMeasurement() {
		return measurement;
	}

	public void setMeasurement(String measurement) {
		this.measurement = measurement;
	}

	public String getPackaging() {
		return packaging;
	}

	public void setPackaging(String packaging) {
		this.packaging = packaging;
	}

	public int getPackageSize() {
		return packageSize;
	}

	public void setPackageSize(int packageSize) {
		this.packageSize = packageSize;
	}
	
	
	
}
