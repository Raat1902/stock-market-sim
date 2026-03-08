import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public class Portfolio {
    private double cash;
    private final Map<String, Integer> shares = new LinkedHashMap<>();

    public Portfolio(double startingCash) {
        this.cash = startingCash;
    }

    public double getCash() {
        return cash;
    }

    public Map<String, Integer> getShares() {
        return shares;
    }

    public int getSharesOf(String ticker) {
        return shares.getOrDefault(ticker, 0);
    }

    public boolean buy(StockMarket market, String ticker, int qty) {
        if (qty <= 0) return false;

        Stock stock = market.getStock(ticker);
        if (stock == null) return false;

        double cost = stock.getPrice() * qty;
        if (cost > cash) return false;

        cash -= cost;
        String key = stock.getTicker();
        shares.put(key, getSharesOf(key) + qty);
        return true;
    }

    public boolean sell(StockMarket market, String ticker, int qty) {
        if (qty <= 0) return false;

        Stock stock = market.getStock(ticker);
        if (stock == null) return false;

        String key = stock.getTicker();
        int owned = getSharesOf(key);
        if (qty > owned) return false;

        double proceeds = stock.getPrice() * qty;
        cash += proceeds;

        int left = owned - qty;
        if (left == 0) shares.remove(key);
        else shares.put(key, left);

        return true;
    }

    public double totalValue(StockMarket market) {
        double value = cash;
        for (Map.Entry<String, Integer> e : shares.entrySet()) {
            Stock s = market.getStock(e.getKey());
            if (s != null) value += s.getPrice() * e.getValue();
        }
        return value;
    }

    public void print(StockMarket market) {
        System.out.println("\n=== Your Portfolio ===");
        System.out.printf(Locale.ROOT, "Cash: $%.2f%n", cash);

        if (shares.isEmpty()) {
            System.out.println("Holdings: (none)");
        } else {
            System.out.println("Holdings:");
            for (Map.Entry<String, Integer> e : shares.entrySet()) {
                Stock s = market.getStock(e.getKey());
                double price = (s == null) ? 0.0 : s.getPrice();
                double posValue = price * e.getValue();
                System.out.printf(Locale.ROOT, " - %s: %d shares @ $%.2f = $%.2f%n",
                        e.getKey(), e.getValue(), price, posValue);
            }
        }

        System.out.printf(Locale.ROOT, "Total Value: $%.2f%n", totalValue(market));
    }
}