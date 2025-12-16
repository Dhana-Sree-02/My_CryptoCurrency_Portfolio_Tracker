import java.io.*;
import java.util.*;

class PortfolioManager {

    private Map<String, List<Trade>> portfolio = new HashMap<>();
    private ValuationService valuationService = new SimpleValuationService();

    public void addTrade(String symbol, double qty, double price)
            throws InvalidTradeException {

        symbol = symbol.toUpperCase();

        if (qty <= 0 || price <= 0) {
            throw new InvalidTradeException("Quantity and price must be positive");
        }

        portfolio
            .computeIfAbsent(symbol, k -> new ArrayList<>())
            .add(new Trade(symbol, qty, price));

        System.out.println("Trade added successfully");
    }

    public void showHoldings(Map<String, Double> prices)
            throws SymbolNotFoundException {

        System.out.println("\n=== Holdings ===");

        for (String symbol : portfolio.keySet()) {
            if (!prices.containsKey(symbol)) {
                throw new SymbolNotFoundException(
                        "Price not found for symbol: " + symbol);
            }
        }

        portfolio.entrySet().stream()
            .map(entry -> {
                String symbol = entry.getKey();
                List<Trade> trades = entry.getValue();

                double currentPrice = prices.get(symbol);
                double avg = valuationService.calculateAverageBuyPrice(trades);
                double qty = trades.stream().mapToDouble(Trade::getQuantity).sum();
                double pnl = valuationService.calculatePnL(trades, currentPrice);
                double pct = (avg * qty == 0) ? 0 : (pnl / (avg * qty)) * 100;

                return new Object[]{symbol, qty, avg, pnl, pct};
            })
            .sorted((a, b) -> Double.compare((double) b[3], (double) a[3]))
            .forEach(arr -> System.out.printf(
                "%s | Qty: %.2f | Avg: %.2f | PnL: %.2f | %%: %.2f%n",
                arr[0], arr[1], arr[2], arr[3], arr[4]
            ));
    }

    public void exportReport(Map<String, Double> prices)
            throws IOException, SymbolNotFoundException {

        try (PrintWriter pw = new PrintWriter(new FileWriter("pnl_report.csv"))) {
            pw.println("Symbol,Quantity,AvgPrice,PnL,Profit%");

            for (String symbol : portfolio.keySet()) {
                if (!prices.containsKey(symbol)) {
                    throw new SymbolNotFoundException(
                            "Price not found for symbol: " + symbol);
                }

                List<Trade> trades = portfolio.get(symbol);
                double avg = valuationService.calculateAverageBuyPrice(trades);
                double qty = trades.stream().mapToDouble(Trade::getQuantity).sum();
                double pnl = valuationService.calculatePnL(trades, prices.get(symbol));
                double pct = (avg * qty == 0) ? 0 : (pnl / (avg * qty)) * 100;

                pw.printf("%s,%.2f,%.2f,%.2f,%.2f%n",
                        symbol, qty, avg, pnl, pct);
            }
        }

        System.out.println("pnl_report.csv exported successfully");
    }
}
