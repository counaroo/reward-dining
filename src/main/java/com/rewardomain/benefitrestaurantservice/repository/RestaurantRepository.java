package com.rewardomain.benefitrestaurantservice.repository;

import com.rewardomain.benefitrestaurantservice.bean.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository extends JpaRepository <Restaurant, Long> {
    Restaurant findByNumber(long number);
}
