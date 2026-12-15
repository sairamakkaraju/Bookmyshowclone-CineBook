package com.bms.customerservice.entity;

import java.time.LocalDate;

import java.time.LocalTime;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class Ticket {
	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private long id;
	private long customerId;
	private long theaterId;
	private String username;
	private String seatno;
	private String showtime;
	private String moviename;
	private int screenno;
	private double totalamount;
	private LocalDate date;
	private String languge;
	private LocalDate bookingdate;
	private boolean paymentStatus;
	private long showId;
	   private String cancellationStatus = "NOT_CANCELLED";
	
	public Ticket() {
		super();
	}

	public Ticket(long id, long customerId, long theaterId, String username, String seatno, String showtime,
			String moviename, int screenno, double totalamount, LocalDate date, String languge, LocalDate bookingdate,
			boolean paymentStatus, long showId, String cancellationStatus) {
		super();
		this.id = id;
		this.customerId = customerId;
		this.theaterId = theaterId;
		this.username = username;
		this.seatno = seatno;
		this.showtime = showtime;
		this.moviename = moviename;
		this.screenno = screenno;
		this.totalamount = totalamount;
		this.date = date;
		this.languge = languge;
		this.bookingdate = bookingdate;
		this.paymentStatus = paymentStatus;
		this.showId = showId;
		this.cancellationStatus = cancellationStatus;
	}

	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public long getCustomerId() {
		return customerId;
	}

	public void setCustomerId(long customerId) {
		this.customerId = customerId;
	}

	public long getTheaterId() {
		return theaterId;
	}

	public void setTheaterId(long theaterId) {
		this.theaterId = theaterId;
	}

	public String getUsername() {
		return username;
	}

	public void setUsername(String username) {
		this.username = username;
	}

	public String getSeatno() {
		return seatno;
	}

	public void setSeatno(String seatno) {
		this.seatno = seatno;
	}

	public String getShowtime() {
		return showtime;
	}

	public void setShowtime(String showtime) {
		this.showtime = showtime;
	}

	public String getMoviename() {
		return moviename;
	}

	public void setMoviename(String moviename) {
		this.moviename = moviename;
	}

	public int getScreenno() {
		return screenno;
	}

	public void setScreenno(int screenno) {
		this.screenno = screenno;
	}

	public double getTotalamount() {
		return totalamount;
	}

	public void setTotalamount(double totalamount) {
		this.totalamount = totalamount;
	}

	public LocalDate getDate() {
		return date;
	}

	public void setDate(LocalDate date) {
		this.date = date;
	}

	public String getLanguge() {
		return languge;
	}

	public void setLanguge(String languge) {
		this.languge = languge;
	}

	public LocalDate getBookingdate() {
		return bookingdate;
	}

	public void setBookingdate(LocalDate bookingdate) {
		this.bookingdate = bookingdate;
	}

	public boolean isPaymentStatus() {
		return paymentStatus;
	}

	public void setPaymentStatus(boolean paymentStatus) {
		this.paymentStatus = paymentStatus;
	}

	public long getShowId() {
		return showId;
	}

	public void setShowId(long showId) {
		this.showId = showId;
	}

	public String getCancellationStatus() {
		return cancellationStatus;
	}

	public void setCancellationStatus(String cancellationStatus) {
		this.cancellationStatus = cancellationStatus;
	}

	
}
