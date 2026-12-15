package com.ecobite.impactservice.calculator;

import com.ecobite.impactservice.entity.FoodCategory;

public interface CarbonCalculator {

    FoodCategory getCategory();

    double calculateCo2eKg(double weightKg);

    double calculateEstimatedMeals(double weightKg);

    String getFactorVersion();
}
