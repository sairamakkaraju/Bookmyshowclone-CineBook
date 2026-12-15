package com.bms.theaterservice.dto;

public class createMovieDto {

	private String title;
	private String description;
	private String casts;
	private double duration;
	private String language;
	private String posterUrl;
	public createMovieDto() {
		super();
	}
	public createMovieDto(String title, String description, String casts, double duration, String language,
			String posterUrl) {
		super();
		this.title = title;
		this.description = description;
		this.casts = casts;
		this.duration = duration;
		this.language = language;
		this.posterUrl = posterUrl;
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
	public void setCasts(String casts) {
		this.casts = casts;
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
	@Override
	public String toString() {
		return "createMovieDto [title=" + title + ", description=" + description + ", casts=" + casts + ", duration="
				+ duration + ", language=" + language + ", posterUrl=" + posterUrl + "]";
	}
	
	
	
	
}
