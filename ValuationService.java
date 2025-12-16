import java.util.List;

interface ValuationService {
    double calculateAverageBuyPrice(List<Trade> trades);
    double calculatePnL(List<Trade> trades, double currentPrice);
}
