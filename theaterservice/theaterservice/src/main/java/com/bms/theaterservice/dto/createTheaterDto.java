package com.bms.theaterservice.dto;

public class createTheaterDto {
	private String name;
	private String description;
	private String city;
	private long phone;
	private String mail;
	private String address;
	private int totalscreens;
	private String status;
	public createTheaterDto() {
		super();
	}
	public createTheaterDto(String name, String description, String city, long phone, String mail, String address,
			int totalscreens, String status) {
		super();
		this.name = name;
		this.description = description;
		this.city = city;
		this.phone = phone;
		this.mail = mail;
		this.address = address;
		this.totalscreens = totalscreens;
		this.status = status;
	}
	public String getName() {
		return name;
	}
	public void setName(String name) {
		this.name = name;
	}
	public String getDescription() {
		return description;
	}
	public void setDescription(String description) {
		this.description = description;
	}
	public String getCity() {
		return city;
	}
	public void setCity(String city) {
		this.city = city;
	}
	public long getPhone() {
		return phone;
	}
	public void setPhone(long phone) {
		this.phone = phone;
	}
	public String getMail() {
		return mail;
	}
	public void setMail(String mail) {
		this.mail = mail;
	}
	public String getAddress() {
		return address;
	}
	public void setAddress(String address) {
		this.address = address;
	}
	public int getTotalscreens() {
		return totalscreens;
	}
	public void setTotalscreens(int totalscreens) {
		this.totalscreens = totalscreens;
	}
	public String getStatus() {
		return status;
	}
	public void setStatus(String status) {
		this.status = status;
	}
	@Override
	public String toString() {
		return "createTheaterDto [name=" + name + ", description=" + description + ", city=" + city + ", phone=" + phone
				+ ", mail=" + mail + ", address=" + address + ", totalscreens=" + totalscreens + ", status=" + status
				+ "]";
	}
	
	
}
