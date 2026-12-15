package com.bms.theaterservice.dto;

public class MovieDto {

    private Long id;
    private String title;
    private String description;
    private String posterUrl;
    
	public MovieDto() {
		super();
	}

	public MovieDto(Long id, String title, String description, String posterUrl) {
		super();
		this.id = id;
		this.title = title;
		this.description = description;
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

	public String getPosterUrl() {
		return posterUrl;
	}

	public void setPosterUrl(String posterUrl) {
		this.posterUrl = posterUrl;
	}

	@Override
	public String toString() {
		return "MovieDto [id=" + id + ", title=" + title + ", description=" + description + ", posterUrl=" + posterUrl
				+ "]";
	}

   

   
}