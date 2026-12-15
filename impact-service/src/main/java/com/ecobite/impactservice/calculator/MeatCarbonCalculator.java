package com.ecobite.impactservice.calculator;

import com.ecobite.impactservice.entity.FoodCategory;
import org.springframework.stereotype.Component;

@Component
public class MeatCarbonCalculator extends AbstractCarbonCalculator {

    private static final double CO2E_FACTOR_PER_KG = 27.0;

    @Override
    public FoodCategory getCategory() {
        return FoodCategory.MEAT;
    }

    @Override
    protected double getCo2eFactorPerKg() {
        return CO2E_FACTOR_PER_KG;
    }
}
