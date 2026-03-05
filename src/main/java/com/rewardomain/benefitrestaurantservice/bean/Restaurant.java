package com.rewardomain.benefitrestaurantservice.bean;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;

@Entity
public class Restaurant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;

    @Column(name = "merchant_number")
    private long number;

    private String name;

    @Column(name = "benefit_percentage")
    private double percentage;

    @Column(name = "benefit_availability_policy")
    private String availability;

    /// TO LOOK AT THIS PART FOR LOAD BALANCING
    @Transient
    @JsonProperty("executionChain")
    private String executionChain;

    public void setId(long id) {
        this.id = id;
    }

    public long getNumber() {
        return number;
    }

    public void setNumber(long number) {
        this.number = number;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public double getPercentage() {
        return percentage;
    }

    public void setPercentage(double percentage) {
        this.percentage = percentage;
    }

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public long getId() {
        return id;
    }

    public String getExecutionChain() {
        return executionChain;
    }

    public void setExecutionChain(String executionChain) {
        this.executionChain = executionChain;
    }
}
