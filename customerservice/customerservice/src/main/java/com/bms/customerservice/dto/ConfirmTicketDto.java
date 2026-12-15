package com.bms.customerservice.dto;

public class ConfirmTicketDto {

    private String moviename;
    
    private String date;
    private String time;
    private String language;
    private int noOfSeats;
    private String seatno;
    private double ticketPrice;
    private double convenienceFees;
    private String theatreName;
    private int screenNo;
    private double totalPrice;
    private String customer;
    private String customerNo;
    private long showId;
    private long theaterId;

    public long getShowId() {
        return showId;
    }
    

	public ConfirmTicketDto() {
		super();
	}


	public ConfirmTicketDto(String moviename, String date, String time, String language, int noOfSeats, String seatno,
			double ticketPrice, double convenienceFees, String theatreName, int screenNo, double totalPrice,
			String customer, String customerNo, long showId, long theaterId) {
		super();
		this.moviename = moviename;
		this.date = date;
		this.time = time;
		this.language = language;
		this.noOfSeats = noOfSeats;
		this.seatno = seatno;
		this.ticketPrice = ticketPrice;
		this.convenienceFees = convenienceFees;
		this.theatreName = theatreName;
		this.screenNo = screenNo;
		this.totalPrice = totalPrice;
		this.customer = customer;
		this.customerNo = customerNo;
		this.showId = showId;
		this.theaterId = theaterId;
	}


	public String getMoviename() {
		return moviename;
	}


	public void setMoviename(String moviename) {
		this.moviename = moviename;
	}


	public String getDate() {
		return date;
	}


	public void setDate(String date) {
		this.date = date;
	}


	public String getTime() {
		return time;
	}


	public void setTime(String time) {
		this.time = time;
	}


	public String getLanguage() {
		return language;
	}


	public void setLanguage(String language) {
		this.language = language;
	}


	public int getNoOfSeats() {
		return noOfSeats;
	}


	public void setNoOfSeats(int noOfSeats) {
		this.noOfSeats = noOfSeats;
	}


	public String getSeatno() {
		return seatno;
	}


	public void setSeatno(String seatno) {
		this.seatno = seatno;
	}


	public double getTicketPrice() {
		return ticketPrice;
	}


	public void setTicketPrice(double ticketPrice) {
		this.ticketPrice = ticketPrice;
	}


	public double getConvenienceFees() {
		return convenienceFees;
	}


	public void setConvenienceFees(double convenienceFees) {
		this.convenienceFees = convenienceFees;
	}


	public String getTheatreName() {
		return theatreName;
	}


	public void setTheatreName(String theatreName) {
		this.theatreName = theatreName;
	}


	public int getScreenNo() {
		return screenNo;
	}


	public void setScreenNo(int screenNo) {
		this.screenNo = screenNo;
	}


	public double getTotalPrice() {
		return totalPrice;
	}


	public void setTotalPrice(double totalPrice) {
		this.totalPrice = totalPrice;
	}


	public String getCustomer() {
		return customer;
	}


	public void setCustomer(String customer) {
		this.customer = customer;
	}


	public String getCustomerNo() {
		return customerNo;
	}


	public void setCustomerNo(String customerNo) {
		this.customerNo = customerNo;
	}


	public long getTheaterId() {
		return theaterId;
	}


	public void setTheaterId(long theaterId) {
		this.theaterId = theaterId;
	}


	public void setShowId(long showId) {
		this.showId = showId;
	}


	@Override
	public String toString() {
		return "ConfirmTicketDto [moviename=" + moviename + ", date=" + date + ", time=" + time + ", language="
				+ language + ", noOfSeats=" + noOfSeats + ", seatno=" + seatno + ", ticketPrice=" + ticketPrice
				+ ", convenienceFees=" + convenienceFees + ", theatreName=" + theatreName + ", screenNo=" + screenNo
				+ ", totalPrice=" + totalPrice + ", customer=" + customer + ", customerNo=" + customerNo + ", showId="
				+ showId + ", theaterId=" + theaterId + "]";
	}


	
    
}