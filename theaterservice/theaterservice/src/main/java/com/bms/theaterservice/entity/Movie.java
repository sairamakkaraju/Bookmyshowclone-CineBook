package com.bms.theaterservice.entity;


import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Movie {

	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
	
	private String title;
	private String description;
	private String casts;
	private double duration;
	private String language;
	
	@Column(length = 1000)
	private String posterUrl;
	

	public Movie() {
		super();
	}

	public Movie(Long id, String title, String description, String casts, double duration, String language,String posterUrl) {
		super();
		this.id = id;
		this.title = title;
		this.description = description;
		this.casts = casts;
		this.duration = duration;
		this.language = language;
		this.posterUrl = posterUrl;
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

	public String getCasts() {
		return casts;
	}

	public void setCasts(String cast) {
		this.casts = cast;
	}

	public double getDuration() {
		return duration;
	}

	public void setDuration(double duration) {
		this.duration = duration;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public String getPosterUrl() {
	    return posterUrl;
	}

	public void setPosterUrl(String posterUrl) {
	    this.posterUrl = posterUrl;
	}
}
