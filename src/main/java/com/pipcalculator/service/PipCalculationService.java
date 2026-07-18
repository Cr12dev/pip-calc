package com.pipcalculator.service;

import com.pipcalculator.model.AccountCurrency;
import com.pipcalculator.model.CalculationResult;
import com.pipcalculator.model.ForexPair;

public class PipCalculationService {

    public CalculationResult calculate(
            ForexPair pair,
            AccountCurrency accountCurrency,
            double entryPrice,
            double stopLoss,
            double accountBalance,
            double riskPercent,
            Double conversionRate
    ) {
        if (entryPrice <= 0 || stopLoss <= 0 || accountBalance <= 0 || riskPercent <= 0) {
            return CalculationResult.error("Todos los valores deben ser mayores a cero.");
        }
        if (entryPrice == stopLoss) {
            return CalculationResult.error("El Stop Loss no puede ser igual al precio de entrada.");
        }
        if (riskPercent > 100) {
            return CalculationResult.error("El porcentaje de riesgo no puede superar 100%.");
        }

        double pipSize = pair.getPipSize();
        double slDistancePips = Math.round(Math.abs(entryPrice - stopLoss) / pipSize * 10.0) / 10.0;

        double quotePipValue = pipSize * ForexPair.STANDARD_LOT_UNITS;

        String quoteCcy = pair.getQuoteCurrency();
        String accountCcyCode = accountCurrency.getCode();

        double pipValuePerLot;
        if (quoteCcy.equals(accountCcyCode)) {
            pipValuePerLot = quotePipValue;
        } else if (conversionRate != null && conversionRate > 0) {
            pipValuePerLot = quotePipValue / conversionRate;
        } else {
            return CalculationResult.error(
                "Se necesita la tasa de conversión de " + quoteCcy + " a " + accountCcyCode + "."
            );
        }

        double riskAmount = accountBalance * (riskPercent / 100.0);
        double positionSizeLots = riskAmount / (slDistancePips * pipValuePerLot);
        positionSizeLots = Math.round(positionSizeLots * 10_000.0) / 10_000.0;

        pipValuePerLot = Math.round(pipValuePerLot * 100.0) / 100.0;
        riskAmount = Math.round(riskAmount * 100.0) / 100.0;

        return new CalculationResult(
            slDistancePips, pipValuePerLot,
            positionSizeLots, riskAmount, null
        );
    }
}
