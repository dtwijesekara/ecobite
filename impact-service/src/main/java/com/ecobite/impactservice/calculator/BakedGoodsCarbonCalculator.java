package com.ecobite.impactservice.calculator;

import com.ecobite.impactservice.entity.FoodCategory;
import org.springframework.stereotype.Component;

@Component
public class BakedGoodsCarbonCalculator extends AbstractCarbonCalculator {

    private static final double CO2E_FACTOR_PER_KG = 1.4;

    @Override
    public FoodCategory getCategory() {
        return FoodCategory.BAKED_GOODS;
    }

    @Override
    protected double getCo2eFactorPerKg() {
        return CO2E_FACTOR_PER_KG;
    }
}
