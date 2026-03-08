import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {
    private static final Path SAVE_FILE = Path.of("save.txt");

    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);

        StockMarket market = new StockMarket();
        Portfolio portfolio = new Portfolio(10_000.00);

        if (Files.exists(SAVE_FILE)) {
            if (load(market, portfolio)) {
                System.out.println("Loaded save.txt ✅");
            } else {
                System.out.println("Could not load save.txt, starting new game.");
                market.seedDefaultStocks();
            }
        } else {
            market.seedDefaultStocks();
        }

        while (true) {
            System.out.println("\n=== Stock Market Simulator (Java) ===");
            System.out.println("Day: " + market.getDay());
            System.out.println("1) View Market");
            System.out.println("2) Buy Stock");
            System.out.println("3) Sell Stock");
            System.out.println("4) View Portfolio");
            System.out.println("5) Next Day (prices change)");
            System.out.println("6) Save & Exit");

            int choice = readInt(in, "Choose (1-6): ");

            if (choice == 1) {
                market.printMarket();

            } else if (choice == 2) {
                market.printMarket();
                String ticker = readNonEmpty(in, "Ticker to buy (example: AAPL): ").toUpperCase(Locale.ROOT);
                int qty = readInt(in, "How many shares? ");
                boolean ok = portfolio.buy(market, ticker, qty);

                if (ok) {
                    System.out.println("Bought " + qty + " shares of " + ticker + ".");
                } else {
                    System.out.println("Buy failed. Check ticker, shares, and cash.");
                }

            } else if (choice == 3) {
                portfolio.print(market);
                String ticker = readNonEmpty(in, "Ticker to sell: ").toUpperCase(Locale.ROOT);
                int qty = readInt(in, "How many shares? ");
                boolean ok = portfolio.sell(market, ticker, qty);

                if (ok) {
                    System.out.println("Sold " + qty + " shares of " + ticker + ".");
                } else {
                    System.out.println("Sell failed. Check ticker and how many you own.");
                }

            } else if (choice == 4) {
                portfolio.print(market);

            } else if (choice == 5) {
                market.nextDay();
                System.out.println("Next day! Prices updated.");

            } else if (choice == 6) {
                if (save(market, portfolio)) {
                    System.out.println("Saved to save.txt ✅");
                } else {
                    System.out.println("Could not save file.");
                }
                System.out.println("Goodbye!");
                break;

            } else {
                System.out.println("Invalid option.");
            }
        }

        in.close();
    }

    private static boolean save(StockMarket market, Portfolio portfolio) {
        try (BufferedWriter w = Files.newBufferedWriter(SAVE_FILE)) {
            w.write("DAY," + market.getDay());
            w.newLine();

            w.write("CASH," + portfolio.getCash());
            w.newLine();

            for (Stock s : market.getStocks().values()) {
                w.write("STOCK," + s.getTicker() + "," + s.getName() + "," + s.getPrice());
                w.newLine();
            }

            for (Map.Entry<String, Integer> e : portfolio.getShares().entrySet()) {
                w.write("HOLD," + e.getKey() + "," + e.getValue());
                w.newLine();
            }

            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private static boolean load(StockMarket market, Portfolio portfolio) {
        try (BufferedReader r = Files.newBufferedReader(SAVE_FILE)) {
            market.getStocks().clear();
            portfolio.getShares().clear();

            String line;
            int day = 1;
            double cash = 10_000.00;

            while ((line = r.readLine()) != null) {
                String[] parts = line.split(",", -1);
                if (parts.length == 0) continue;

                if (parts[0].equals("DAY") && parts.length >= 2) {
                    day = Integer.parseInt(parts[1].trim());
                } else if (parts[0].equals("CASH") && parts.length >= 2) {
                    cash = Double.parseDouble(parts[1].trim());
                } else if (parts[0].equals("STOCK") && parts.length >= 4) {
                    String ticker = parts[1].trim();
                    String name = parts[2].trim();
                    double price = Double.parseDouble(parts[3].trim());
                    market.addStock(new Stock(ticker, name, price));
                } else if (parts[0].equals("HOLD") && parts.length >= 3) {
                    String ticker = parts[1].trim().toUpperCase(Locale.ROOT);
                    int qty = Integer.parseInt(parts[2].trim());
                    if (qty > 0) portfolio.getShares().put(ticker, qty);
                }
            }

            // set day + cash by recreating objects simply:
            // (keep it simple: set via reflection-free approach)
            // We'll rebuild portfolio cash by creating a new Portfolio and copying shares is messy,
            // so instead we rely on a tiny workaround: directly modify via buy/sell isn't ideal.
            // Easiest: just use a new Portfolio and return it? but we already have it.
            // So: store cash in a "private" field? not accessible.
            // We'll solve cleanly: write cash into portfolio using a helper method.
            setCash(portfolio, cash);
            setDay(market, day);

            if (market.getStocks().isEmpty()) market.seedDefaultStocks();

            return true;
        } catch (Exception e) {
            return false;
        }
    }

    // Keep it simple: package-level trick without extra files.
    private static void setCash(Portfolio p, double cash) {
        try {
            var f = Portfolio.class.getDeclaredField("cash");
            f.setAccessible(true);
            f.setDouble(p, cash);
        } catch (Exception ignored) {
        }
    }

    private static void setDay(StockMarket m, int day) {
        try {
            var f = StockMarket.class.getDeclaredField("day");
            f.setAccessible(true);
            f.setInt(m, day);
        } catch (Exception ignored) {
        }
    }

    private static int readInt(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("That is not a whole number. Try again.");
            }
        }
    }

    private static String readNonEmpty(Scanner in, String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = in.nextLine().trim();
            if (!s.isEmpty()) return s;
            System.out.println("Please type something.");
        }
    }
}