package com.rewardomain.benefitrestaurantservice.handler;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.rewardomain.benefitrestaurantservice.bean.Restaurant;

@JsonIgnoreProperties(ignoreUnknown = true, value = {"id", "number", "name", "percentage", "availability", "execution_chain"})
public class RestaurantError extends Restaurant {
    @JsonProperty("status_code")
    private Long statusCode;

    @JsonProperty("error_message")
    private String message;

    public RestaurantError(long statusCode, String message) {
        this.statusCode = statusCode;
        this.message = message;
    }

    public Long getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(Long statusCode) {
        this.statusCode = statusCode;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
