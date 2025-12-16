import java.io.*;
import java.util.*;

public class CryptoPortfolio {

    public static void main(String[] args) throws Exception {

        PortfolioManager pm = new PortfolioManager();
        Scanner sc = new Scanner(System.in);
        Map<String, Double> prices = loadPrices("prices.csv");

        while (true) {
            System.out.println("\n===============================");
            System.out.println("   CRYPTO PORTFOLIO TRACKER");
            System.out.println("===============================");
            System.out.println("\n1. Add Trade");
            System.out.println("2. Show Holdings");
            System.out.println("3. Export Report");
            System.out.println("4. Exit");
            System.out.println("===============================");
            System.out.print("Enter your choice (1 to 4): ");
            
            int choice = sc.nextInt();

            try {
                switch (choice) {
                    case 1:
                      System.out.print("Enter Crypto Symbol (e.g. BTC, ETH): ");
                        String sym = sc.next().toUpperCase();
                       System.out.print("Enter Quantity: ");
                        double qty = sc.nextDouble();
                        System.out.print("Enter Buy Price: ");
                        double price = sc.nextDouble();
                        pm.addTrade(sym, qty, price);
                        System.out.println(" Trade added successfully!");
                        break;

                    case 2:
                        pm.showHoldings(prices);
                        break;

                    case 3:
                        pm.exportReport(prices);
                        break;

                    case 4:
                          System.out.println("Thank you for using Crypto Portfolio Tracker ");
                        return;
                }
            } catch (InvalidTradeException | SymbolNotFoundException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static Map<String, Double> loadPrices(String file)
            throws IOException {

        Map<String, Double> prices = new HashMap<>();

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] arr = line.split(",");
                prices.put(arr[0].trim().toUpperCase(),
                           Double.parseDouble(arr[1].trim()));
            }
        }
        return prices;
    }
}
