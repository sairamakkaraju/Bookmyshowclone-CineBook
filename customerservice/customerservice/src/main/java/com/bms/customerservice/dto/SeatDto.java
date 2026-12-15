package com.bms.customerservice.dto;

public class SeatDto {
	private int id;
	private String seatno;
	private String category;
	private String status;

	public int getId() {
		return id;
	}

	public SeatDto(int id, String seatno, String category, String status) {
		super();
		this.id = id;
		this.seatno = seatno;
		this.category = category;
		this.status = status;
	}

	public String getSeatno() {
		return seatno;
	}

	public void setSeatno(String seatno) {
		this.seatno = seatno;
	}

	public String getCategory() {
		return category;
	}

	public void setCategory(String category) {
		this.category = category;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public void setId(int id) {
		this.id = id;
	}


	
	
}