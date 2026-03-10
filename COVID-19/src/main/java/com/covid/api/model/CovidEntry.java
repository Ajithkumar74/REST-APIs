package com.covid.api.model;

import jakarta.persistence.*;

@Entity
@Table(name = "covid_entries")
public class CovidEntry {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	private String country;
    private long active;
    private long death;
    private long recovered;
    
    // Default constructor (required by JPA)
    public CovidEntry() {}

	public CovidEntry(String country, long active, long death, long recovered) {
		super();
		this.country = country;
		this.active = active;
		this.death = death;
		this.recovered = recovered;
	}

	public CovidEntry(Long id, String country, long active, long death, long recovered) {
		super();
		this.id = id;
		this.country = country;
		this.active = active;
		this.death = death;
		this.recovered = recovered;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getCountry() {
		return country;
	}

	public void setCountry(String country) {
		this.country = country;
	}

	public long getActive() {
		return active;
	}

	public void setActive(long active) {
		this.active = active;
	}

	public long getDeath() {
		return death;
	}

	public void setDeath(long death) {
		this.death = death;
	}

	public long getRecovered() {
		return recovered;
	}

	public void setRecovered(long recovered) {
		this.recovered = recovered;
	}
	
    
}
