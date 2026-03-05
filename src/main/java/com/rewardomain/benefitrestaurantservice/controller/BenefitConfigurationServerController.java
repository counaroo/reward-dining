package com.rewardomain.benefitrestaurantservice.controller;

import java.util.List;

import com.rewardomain.benefitrestaurantservice.bean.BenefitConfigurationServer;
import com.rewardomain.benefitrestaurantservice.bean.Restaurant;
import com.rewardomain.benefitrestaurantservice.configuration.Configuration;
import com.rewardomain.benefitrestaurantservice.handler.RestaurantError;
import com.rewardomain.benefitrestaurantservice.repository.RestaurantRepository;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
public class BenefitConfigurationServerController {

    @Autowired
    private RestaurantRepository repository;

    @Autowired
    private Configuration configuration;

    @Autowired
    private Environment environment;

    private Logger logger = LoggerFactory.getLogger(BenefitConfigurationServerController.class);

    @GetMapping("/benefitserver")
    public BenefitConfigurationServer getBenefiServer() {
        return new BenefitConfigurationServer(
                configuration.getType(), configuration.getName()
        );
    }

    // Lecture du taux de rémunération d'un restaurant
    @Retry(name = "benefit-restaurant", fallbackMethod = "defaultResponse")
//    @CircuitBreaker(name = "benefit-restaurant", fallbackMethod = "defaultResponse")
    @GetMapping("/benefit-restaurant/merchants/{merchant_number}")
    public ResponseEntity<Restaurant> getRestaurant(@PathVariable long merchant_number) {

        logger.info("Benefit Restaurant Service call received");

        Restaurant restaurant = repository.findByNumber(merchant_number);

        // We get the port of the instance
        String port = environment.getProperty("local.server.port");

        if (restaurant == null) {
            new ResponseEntity<>(HttpStatusCode.valueOf(404));
            throw new RuntimeException("Restaurant not found for number: " + merchant_number + ".");
        }
        /// LOOK HERE FOR THE CHANGE LOAD BALANCER TESTING
        restaurant.setExecutionChain("restaurant-service instance: " + port);

        return new ResponseEntity<>(restaurant, HttpStatusCode.valueOf(200));
    }

    // Ajout d'un restaurant dans le réseau
    @PostMapping("/benefit-restaurant/merchants/")
    public ResponseEntity<Restaurant> addRestaurant(@RequestBody Restaurant restaurant) {
        Restaurant savedRestaurant = repository.save(restaurant);
        return new ResponseEntity<>(savedRestaurant, HttpStatus.CREATED);
    }

    // Lecture des restaurants du réseau
    @GetMapping("/benefit-restaurant/merchants/")
    public ResponseEntity<List<Restaurant>> getAllRestaurants() {
        List<Restaurant> restaurants = repository.findAll();
        return new ResponseEntity<>(restaurants, HttpStatus.OK);
    }

    // Suspension/Rétablissement de la participation d'un restaurant au programme
    @PutMapping("/benefit-restaurant/merchants/{merchant_number}/{availability}")
    public ResponseEntity<Restaurant> setRestaurantAvailability(@PathVariable long merchant_number,
            @PathVariable String availability) {
        Restaurant restaurant = repository.findByNumber(merchant_number);
        if (restaurant == null) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
        restaurant.setAvailability(availability);
        repository.save(restaurant);
        return new ResponseEntity<>(restaurant, HttpStatus.OK);
    }

    // Méthode de repli en cas d'échec du service
    public ResponseEntity<Restaurant> defaultResponse(RuntimeException e){
        HttpStatusCode httpStatusCode = HttpStatusCode.valueOf(404);
        return new ResponseEntity<>(new RestaurantError
                (
                    404L,
                    e.getMessage()
                ),
                httpStatusCode
        );
    }
}
