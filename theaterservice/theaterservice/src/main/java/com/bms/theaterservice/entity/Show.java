package com.bms.theaterservice.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;

@Entity
public class Show {
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
	private String title;
	private String description;
	private String language;
	private String date;
	private String time;
	private int screenno;
	private double duration;
	private int capacity;
	private double price;
	private String status;
	
	@ManyToOne
	private Theater theater;
	
	@ManyToOne
	private Movie movie;
	
	@OneToMany(mappedBy = "show", cascade =CascadeType.ALL)
	private List<Seat> seats = new ArrayList<>();

	public Show() {
		super();
	}

	public Show(Long id, String title, String description, String language, String date, String time, int screenno,
			double duration, int capacity, double price, String status, Theater theater, Movie movie,
			List<Seat> seats) {
		super();
		this.id = id;
		this.title = title;
		this.description = description;
		this.language = language;
		this.date = date;
		this.time = time;
		this.screenno = screenno;
		this.duration = duration;
		this.capacity = capacity;
		this.price = price;
		this.status = status;
		this.theater = theater;
		this.movie = movie;
		this.seats = seats;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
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

	public int getScreenno() {
		return screenno;
	}

	public void setScreenno(int screenno) {
		this.screenno = screenno;
	}

	public double getDuration() {
		return duration;
	}

	public void setDuration(double duration) {
		this.duration = duration;
	}

	public int getCapacity() {
		return capacity;
	}

	public void setCapacity(int capacity) {
		this.capacity = capacity;
	}

	public double getPrice() {
		return price;
	}

	public void setPrice(double price) {
		this.price = price;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}

	public Theater getTheater() {
		return theater;
	}

	public void setTheater(Theater theater) {
		this.theater = theater;
	}

	public Movie getMovie() {
		return movie;
	}

	public void setMovie(Movie movie) {
		this.movie = movie;
	}

	public List<Seat> getSeats() {
		return seats;
	}

	public void setSeats(List<Seat> seats) {
		this.seats = seats;
	}

	
	
}
