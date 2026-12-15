package com.ecobite.impactservice.calculator;

import com.ecobite.impactservice.entity.FoodCategory;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarbonCalculatorTest {

    private final CarbonCalculatorRegistry registry = new CarbonCalculatorRegistry(List.of(
            new MeatCarbonCalculator(),
            new BakedGoodsCarbonCalculator(),
            new ProduceCarbonCalculator(),
            new CannedCarbonCalculator()
    ));

    @Test
    void calculatesForAllCategories() {
        assertEquals(135.0, registry.getCalculator(FoodCategory.MEAT).calculateCo2eKg(5.0));
        assertEquals(7.0, registry.getCalculator(FoodCategory.BAKED_GOODS).calculateCo2eKg(5.0));
        assertEquals(4.5, registry.getCalculator(FoodCategory.PRODUCE).calculateCo2eKg(5.0));
        assertEquals(9.0, registry.getCalculator(FoodCategory.CANNED).calculateCo2eKg(5.0));

        assertEquals(11.11, registry.getCalculator(FoodCategory.BAKED_GOODS).calculateEstimatedMeals(5.0));
        assertEquals("DEMO-1.0", registry.getCalculator(FoodCategory.MEAT).getFactorVersion());
    }

    @Test
    void rejectsInvalidWeights() {
        CarbonCalculator calc = registry.getCalculator(FoodCategory.PRODUCE);
        assertThrows(IllegalArgumentException.class, () -> calc.calculateCo2eKg(0.0));
        assertThrows(IllegalArgumentException.class, () -> calc.calculateCo2eKg(-2.5));
        assertThrows(IllegalArgumentException.class, () -> calc.calculateCo2eKg(Double.NaN));
        assertThrows(IllegalArgumentException.class, () -> calc.calculateCo2eKg(Double.POSITIVE_INFINITY));
    }
}
