package com.bms.theaterservice.entity;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;


@Entity
public class Theater {
	
	@Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;
	private String name;
	private String description;
	private String city;
	private long phone;
	private String mail;
	private String address;
	private int totalscreens;
	private String status;
	
	@JsonIgnore
	@OneToMany(mappedBy = "theater")

	List<Show>allplayingshows;

	public Theater() {
		super();
	}

	public Theater(Long id, String name, String description, String city, long phone, String mail, String address,
			int totalscreens, String status, List<Show> allplayingshows) {
		super();
		this.id = id;
		this.name = name;
		this.description = description;
		this.city = city;
		this.phone = phone;
		this.mail = mail;
		this.address = address;
		this.totalscreens = totalscreens;
		this.status = status;
		this.allplayingshows = allplayingshows;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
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

	public List<Show> getAllplayingshows() {
		return allplayingshows;
	}

	public void setAllplayingshows(List<Show> allplayingshows) {
		this.allplayingshows = allplayingshows;
	}
	
	
	
}
