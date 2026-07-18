# Pip Calculator

A Java Swing desktop application for Forex position sizing. Given instrument, risk, entry price, and stop loss, it calculates the recommended lot size.

## Formula

```
Lots = Risk Amount / (Stop Loss distance in pips × Pip value per lot)
```

Where:
- **Risk Amount** = Account balance × Risk % / 100
- **SL distance in pips** = |Entry - Stop Loss| / Pip size
- **Pip size** = 1 / 10^decimal places (0.0001 for 4-dec, 0.01 for JPY)
- **Pip value per lot** (standard lot = 100,000 units):
  - When account currency matches the pair's quote currency: `pip size × 100,000`
  - Otherwise: `(pip size × 100,000) / conversion rate (quote → account)`

## Requirements

- Java 17+
- Maven 3.6+ (for building)

## Build & Run

```bash
# Build fat JAR
mvn package

# Run
java -jar target/pip-calculator-jar-with-dependencies.jar
```

## Usage

1. Select the **Forex pair** (EUR/USD, USD/JPY, GBP/USD, etc.)
2. Select your **account currency** (USD, EUR, GBP)
3. Enter your **account balance**
4. Enter the **risk percentage** you are willing to lose
5. Enter the **entry price** and **stop loss price**
6. If a **conversion rate** is needed (account currency ≠ pair's quote currency), an extra field appears automatically

The lot size updates live as you type.

## Example

```
Account:          €1,000
Risk:             5% (€50)
Pair:             EUR/USD
Entry:            1.1430
Stop Loss:        1.1000
Conversion rate:  1.0 (USD → EUR)

Pip size:         0.0001
SL distance:      |1.1430 - 1.1000| / 0.0001 = 430 pips
Pip value/lot:    (0.0001 × 100,000) / 1.0 = €10
Lots:             €50 / (430 × €10) = 0.0116
```

## Docker (Linux only)

```bash
docker compose up --build
```

Requires X11 forwarding. On macOS, run the JAR directly or use XQuartz.

## Project Structure

```
src/main/java/com/pipcalculator/
├── PipCalculatorApp.java          # Entry point
├── model/
│   ├── ForexPair.java             # 10 major pairs with pip decimals
│   ├── AccountCurrency.java       # USD, EUR, GBP
│   └── CalculationResult.java     # Result record
├── service/
│   └── PipCalculationService.java # Position sizing logic
└── ui/
    ├── MainFrame.java             # Main window
    └── CalculationPanel.java      # Input form + result display
```

## License

MIT
