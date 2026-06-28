import java.io.*;
import java.util.*;

//-------------------- Stock Class --------------------
class Stock {
    private String symbol;
    private String companyName;
    private double price;

    public Stock(String symbol, String companyName, double price) {
        this.symbol = symbol;
        this.companyName = companyName;
        this.price = price;
    }

    public String getSymbol() {
        return symbol;
    }

    public String getCompanyName() {
        return companyName;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}

//-------------------- Transaction Class --------------------
class Transaction {
    private String type;
    private String stockSymbol;
    private int quantity;
    private double price;
    private Date date;

    public Transaction(String type, String stockSymbol, int quantity, double price) {
        this.type = type;
        this.stockSymbol = stockSymbol;
        this.quantity = quantity;
        this.price = price;
        this.date = new Date();
    }

    @Override
    public String toString() {
        return date + " | " + type + " | " + stockSymbol +
                " | Qty: " + quantity + " | Price: $" + price;
    }
}

//-------------------- User Class --------------------
class User implements Serializable {

    private static final long serialVersionUID = 1L;

    private String name;
    private double balance;
    private HashMap<String, Integer> portfolio;

    transient private ArrayList<Transaction> transactions;

    public User(String name, double balance) {
        this.name = name;
        this.balance = balance;
        portfolio = new HashMap<>();
        transactions = new ArrayList<>();
    }

    public void buyStock(Stock stock, int quantity) {

        double total = stock.getPrice() * quantity;

        if (balance < total) {
            System.out.println("Insufficient Balance!");
            return;
        }

        balance -= total;

        portfolio.put(stock.getSymbol(),
                portfolio.getOrDefault(stock.getSymbol(), 0) + quantity);

        transactions.add(new Transaction("BUY",
                stock.getSymbol(),
                quantity,
                stock.getPrice()));

        System.out.println("Stock Purchased Successfully.");
    }

    public void sellStock(Stock stock, int quantity) {

        if (!portfolio.containsKey(stock.getSymbol())
                || portfolio.get(stock.getSymbol()) < quantity) {

            System.out.println("Not enough shares.");
            return;
        }

        balance += stock.getPrice() * quantity;

        portfolio.put(stock.getSymbol(),
                portfolio.get(stock.getSymbol()) - quantity);

        if (portfolio.get(stock.getSymbol()) == 0)
            portfolio.remove(stock.getSymbol());

        transactions.add(new Transaction("SELL",
                stock.getSymbol(),
                quantity,
                stock.getPrice()));

        System.out.println("Stock Sold Successfully.");
    }

    public void displayPortfolio(Market market) {

        System.out.println("\n------ Portfolio ------");

        System.out.println("Cash Balance : $" + balance);

        double total = balance;

        if (portfolio.isEmpty()) {
            System.out.println("No Stocks Owned.");
        }

        for (String symbol : portfolio.keySet()) {

            int qty = portfolio.get(symbol);

            Stock stock = market.getStock(symbol);

            double value = qty * stock.getPrice();

            total += value;

            System.out.println(symbol +
                    " | Quantity : " + qty +
                    " | Current Price : $" + stock.getPrice() +
                    " | Value : $" + value);
        }

        System.out.println("--------------------------");
        System.out.println("Total Portfolio Value : $" + total);
    }

    public void showTransactions() {

        System.out.println("\nTransaction History");

        if (transactions.isEmpty()) {
            System.out.println("No Transactions.");
            return;
        }

        for (Transaction t : transactions)
            System.out.println(t);
    }
}

//-------------------- Market Class --------------------
class Market {

    private HashMap<String, Stock> stocks;

    public Market() {

        stocks = new HashMap<>();

        stocks.put("AAPL", new Stock("AAPL", "Apple", 180));
        stocks.put("GOOG", new Stock("GOOG", "Google", 140));
        stocks.put("TSLA", new Stock("TSLA", "Tesla", 250));
        stocks.put("AMZN", new Stock("AMZN", "Amazon", 130));
        stocks.put("MSFT", new Stock("MSFT", "Microsoft", 320));
    }

    public void displayMarket() {

        System.out.println("\n------ Market Data ------");

        System.out.printf("%-8s %-15s %-10s\n",
                "Symbol", "Company", "Price");

        for (Stock stock : stocks.values()) {

            System.out.printf("%-8s %-15s $%.2f\n",
                    stock.getSymbol(),
                    stock.getCompanyName(),
                    stock.getPrice());
        }
    }

    public Stock getStock(String symbol) {
        return stocks.get(symbol);
    }

    public boolean containsStock(String symbol) {
        return stocks.containsKey(symbol);
    }
}

//-------------------- Main Class --------------------
public class StockTradingPlatform {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        Market market = new Market();

        User user = new User("Investor", 10000);

        int choice;

        do {

            System.out.println("\n====== STOCK TRADING PLATFORM ======");

            System.out.println("1. View Market");
            System.out.println("2. Buy Stock");
            System.out.println("3. Sell Stock");
            System.out.println("4. View Portfolio");
            System.out.println("5. Transaction History");
            System.out.println("6. Save Portfolio");
            System.out.println("7. Exit");

            System.out.print("Enter Choice : ");

            choice = sc.nextInt();

            switch (choice) {

                case 1:

                    market.displayMarket();
                    break;

                case 2:

                    System.out.print("Enter Stock Symbol : ");
                    String buy = sc.next().toUpperCase();

                    if (!market.containsStock(buy)) {
                        System.out.println("Invalid Stock.");
                        break;
                    }

                    System.out.print("Enter Quantity : ");
                    int qty = sc.nextInt();

                    user.buyStock(market.getStock(buy), qty);

                    break;

                case 3:

                    System.out.print("Enter Stock Symbol : ");
                    String sell = sc.next().toUpperCase();

                    if (!market.containsStock(sell)) {
                        System.out.println("Invalid Stock.");
                        break;
                    }

                    System.out.print("Enter Quantity : ");
                    qty = sc.nextInt();

                    user.sellStock(market.getStock(sell), qty);

                    break;

                case 4:

                    user.displayPortfolio(market);
                    break;

                case 5:

                    user.showTransactions();
                    break;

                case 6:

                    try {

                        ObjectOutputStream out =
                                new ObjectOutputStream(
                                        new FileOutputStream("portfolio.dat"));

                        out.writeObject(user);

                        out.close();

                        System.out.println("Portfolio Saved Successfully.");

                    } catch (Exception e) {

                        System.out.println("Error Saving File.");
                    }

                    break;

                case 7:

                    System.out.println("Thank You!");
                    break;

                default:

                    System.out.println("Invalid Choice.");

            }

        } while (choice != 7);

        sc.close();
    }
}