package com.bms.theaterservice.dto;

public class ShowDto {

	 private Long id;
		private String title;
		private String description;
		private String language;
		private String date;
		private String time;
		private int screenno;
		private double duration;
		private long movie_id;
		private long theaterId;
		private int capacity;
		private double price;
		public ShowDto() {
			super();
		}
		public ShowDto(Long id, String title, String description, String language, String date, String time,
				int screenno, double duration, long movie_id, long theaterId, int capacity,
				double price) {
			super();
			this.id = id;
			this.title = title;
			this.description = description;
			this.language = language;
			this.date = date;
			this.time = time;
			this.screenno = screenno;
			this.duration = duration;
			this.movie_id = movie_id;
			this.theaterId = theaterId;
			this.capacity = capacity;
			this.price = price;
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
		public long getMovie_id() {
			return movie_id;
		}
		public void setMovie_id(long movie_id) {
			this.movie_id = movie_id;
		}
		public long getTheaterId() {
			return theaterId;
		}
		public void setTheaterId(long theaterId) {
			this.theaterId = theaterId;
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
		@Override
		public String toString() {
			return "ShowDto [id=" + id + ", title=" + title + ", description=" + description + ", language=" + language
					+ ", date=" + date + ", time=" + time + ", screenno=" + screenno + ", duration=" + duration
					+ ", movie_id=" + movie_id + ", theaterId=" + theaterId + ", theatreName="
					+ ", capacity=" + capacity + ", price=" + price + "]";
		}
		
		
		
}
