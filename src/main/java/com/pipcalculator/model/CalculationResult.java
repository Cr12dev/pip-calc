package com.pipcalculator.model;

public record CalculationResult(
    double slDistancePips,
    double pipValueInAccountCurrency,
    double positionSizeLots,
    double riskAmount,
    String errorMessage
) {

    public static CalculationResult error(String message) {
        return new CalculationResult(0, 0, 0, 0, message);
    }

    public boolean isError() {
        return errorMessage != null && !errorMessage.isEmpty();
    }
}
