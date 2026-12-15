package com.ecobite.impactservice.calculator;

import com.ecobite.impactservice.entity.FoodCategory;
import org.springframework.stereotype.Component;

@Component
public class ProduceCarbonCalculator extends AbstractCarbonCalculator {

    private static final double CO2E_FACTOR_PER_KG = 0.9;

    @Override
    public FoodCategory getCategory() {
        return FoodCategory.PRODUCE;
    }

    @Override
    protected double getCo2eFactorPerKg() {
        return CO2E_FACTOR_PER_KG;
    }
}
