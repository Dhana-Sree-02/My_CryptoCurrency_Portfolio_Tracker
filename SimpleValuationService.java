import java.util.List;

class SimpleValuationService implements ValuationService {

    public double calculateAverageBuyPrice(List<Trade> trades) {
        double totalCost = 0, totalQty = 0;

        for (Trade t : trades) {
            totalCost += t.getPrice() * t.getQuantity();
            totalQty += t.getQuantity();
        }

        return totalQty == 0 ? 0 : totalCost / totalQty;
    }

    public double calculatePnL(List<Trade> trades, double currentPrice) {
        double avg = calculateAverageBuyPrice(trades);
        double qty = trades.stream().mapToDouble(Trade::getQuantity).sum();
        return qty * (currentPrice - avg);
    }
}
