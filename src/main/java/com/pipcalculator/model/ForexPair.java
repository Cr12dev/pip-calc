package com.pipcalculator.model;

public enum ForexPair {
    EUR_USD("EUR/USD", "EUR", "USD", 4),
    GBP_USD("GBP/USD", "GBP", "USD", 4),
    AUD_USD("AUD/USD", "AUD", "USD", 4),
    NZD_USD("NZD/USD", "NZD", "USD", 4),
    USD_JPY("USD/JPY", "USD", "JPY", 2),
    USD_CHF("USD/CHF", "USD", "CHF", 4),
    USD_CAD("USD/CAD", "USD", "CAD", 4),
    EUR_JPY("EUR/JPY", "EUR", "JPY", 2),
    GBP_JPY("GBP/JPY", "GBP", "JPY", 2),
    EUR_GBP("EUR/GBP", "EUR", "GBP", 4);

    private final String label;
    private final String baseCurrency;
    private final String quoteCurrency;
    private final int pipDecimals;

    ForexPair(String label, String baseCurrency, String quoteCurrency, int pipDecimals) {
        this.label = label;
        this.baseCurrency = baseCurrency;
        this.quoteCurrency = quoteCurrency;
        this.pipDecimals = pipDecimals;
    }

    public String getLabel() {
        return label;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public String getQuoteCurrency() {
        return quoteCurrency;
    }

    public int getPipDecimals() {
        return pipDecimals;
    }

    public double getPipSize() {
        return 1.0 / Math.pow(10, pipDecimals);
    }

    public static final double STANDARD_LOT_UNITS = 100_000;

    @Override
    public String toString() {
        return label;
    }
}
