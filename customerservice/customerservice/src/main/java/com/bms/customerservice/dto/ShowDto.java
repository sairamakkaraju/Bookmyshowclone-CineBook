
package com.bms.customerservice.dto;

public class ShowDto {

    private int id;
    private String title;
    private String language;
    private int screenno;
    private String time;
    private String date;
    private Double price;
    private long theaterId;
    private String theaterName;

    public ShowDto() {
        super();
    }

	public ShowDto(int id, String title, String language, int screenno, String time, String date, Double price,
			long theaterId, String theaterName) {
		super();
		this.id = id;
		this.title = title;
		this.language = language;
		this.screenno = screenno;
		this.time = time;
		this.date = date;
		this.price = price;
		this.theaterId = theaterId;
		this.theaterName = theaterName;
	}

	public int getId() {
		return id;
	}

	public void setId(int id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getLanguage() {
		return language;
	}

	public void setLanguage(String language) {
		this.language = language;
	}

	public int getScreenno() {
		return screenno;
	}

	public void setScreenno(int screenno) {
		this.screenno = screenno;
	}

	public String getTime() {
		return time;
	}

	public void setTime(String time) {
		this.time = time;
	}

	public String getDate() {
		return date;
	}

	public void setDate(String date) {
		this.date = date;
	}

	public Double getPrice() {
		return price;
	}

	public void setPrice(Double price) {
		this.price = price;
	}

	public long getTheaterId() {
		return theaterId;
	}

	public void setTheaterId(long theaterId) {
		this.theaterId = theaterId;
	}

	public String getTheaterName() {
		return theaterName;
	}

	public void setTheaterName(String theaterName) {
		this.theaterName = theaterName;
	}

	@Override
	public String toString() {
		return "ShowDto [id=" + id + ", title=" + title + ", language=" + language + ", screenno=" + screenno
				+ ", time=" + time + ", date=" + date + ", price=" + price + ", theaterId=" + theaterId
				+ ", theaterName=" + theaterName + "]";
	}
    
	
}