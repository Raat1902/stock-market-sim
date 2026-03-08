import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

public class StockMarket {
    private final Map<String, Stock> stocks = new LinkedHashMap<>();
    private final Random rng = new Random();
    private int day = 1;

    public int getDay() {
        return day;
    }

    public Map<String, Stock> getStocks() {
        return stocks;
    }

    public Stock getStock(String ticker) {
        if (ticker == null) return null;
        return stocks.get(ticker.toUpperCase(Locale.ROOT));
    }

    public void addStock(Stock stock) {
        stocks.put(stock.getTicker().toUpperCase(Locale.ROOT), stock);
    }

    public void seedDefaultStocks() {
        stocks.clear();
        addStock(new Stock("AAPL", "Apple", 180.00));
        addStock(new Stock("MSFT", "Microsoft", 410.00));
        addStock(new Stock("TSLA", "Tesla", 190.00));
        addStock(new Stock("AMZN", "Amazon", 175.00));
        addStock(new Stock("GOOGL", "Alphabet", 150.00));
    }

    public void nextDay() {
        day++;

        for (Stock s : stocks.values()) {
            double pct = (rng.nextInt(101) - 50) / 1000.0; // -0.050 .. +0.050
            double newPrice = s.getPrice() * (1.0 + pct);
            if (newPrice < 1.0) newPrice = 1.0;
            s.setPrice(newPrice);
        }
    }

    public void printMarket() {
        System.out.println("\n=== Market (Day " + day + ") ===");
        for (Stock s : stocks.values()) {
            System.out.printf(Locale.ROOT, "%-6s %-12s $%.2f%n",
                    s.getTicker(),
                    "(" + s.getName() + ")",
                    s.getPrice()
            );
        }
    }
}