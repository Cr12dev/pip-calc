package com.pipcalculator.model;

public enum AccountCurrency {
    USD("$", "USD"),
    EUR("€", "EUR"),
    GBP("£", "GBP");

    private final String symbol;
    private final String code;

    AccountCurrency(String symbol, String code) {
        this.symbol = symbol;
        this.code = code;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCode() {
        return code;
    }

    @Override
    public String toString() {
        return symbol + " " + code;
    }
}
