package com.ecobite.impactservice.calculator;

public abstract class AbstractCarbonCalculator implements CarbonCalculator {

    private static final double ASSUMED_KG_PER_MEAL = 0.45;
    private static final String DEMO_FACTOR_VERSION = "DEMO-1.0";

    protected abstract double getCo2eFactorPerKg();

    @Override
    public double calculateCo2eKg(double weightKg) {
        validateWeight(weightKg);
        return roundTwoDecimals(weightKg * getCo2eFactorPerKg());
    }

    @Override
    public double calculateEstimatedMeals(double weightKg) {
        validateWeight(weightKg);
        return roundTwoDecimals(weightKg / ASSUMED_KG_PER_MEAL);
    }

    @Override
    public String getFactorVersion() {
        return DEMO_FACTOR_VERSION;
    }

    private void validateWeight(double weightKg) {
        if (!Double.isFinite(weightKg) || weightKg <= 0.0) {
            throw new IllegalArgumentException("weightKg must be a finite positive number");
        }
    }

    private double roundTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
