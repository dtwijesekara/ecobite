package com.ecobite.impactservice.calculator;

import com.ecobite.impactservice.entity.FoodCategory;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class CarbonCalculatorRegistry {

    private final Map<FoodCategory, CarbonCalculator> calculators;

    public CarbonCalculatorRegistry(List<CarbonCalculator> calculatorList) {
        this.calculators = new EnumMap<>(FoodCategory.class);
        for (CarbonCalculator calculator : calculatorList) {
            this.calculators.put(calculator.getCategory(), calculator);
        }
    }

    public CarbonCalculator getCalculator(FoodCategory category) {
        if (category == null) {
            throw new IllegalArgumentException("category is required");
        }
        CarbonCalculator calculator = calculators.get(category);
        if (calculator == null) {
            throw new IllegalArgumentException("No CarbonCalculator registered for category: " + category);
        }
        return calculator;
    }
}
