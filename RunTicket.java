////////////Isabel Quinones, 10/21/2025, CS3331, Professor Mejia, Programming Assignment 2
////////////honesty statement must state that you completed this
////////////work entirely on my own without any peers, experts, or the like, with the exception of online resources
import java.io.*;
import java.util.*;

public class RunTicket {
    private static ArrayList<Customer> customers = new ArrayList<>();
    private static ArrayList<Event> events = new ArrayList<>();
    private static Customer loggedIn = null;
    private static final LogManager logger = LogManager.getInstance();

    // filenames (must match assignment)
    private static final String EVENT_INPUT = "EventListPA2(Sheet1).csv";
    private static final String CUSTOMER_INPUT = "CustomerListPA2(Sheet1).csv";

    public static void main(String[] args) {
        loadCustomers(CUSTOMER_INPUT);
        loadEvents(EVENT_INPUT);

        Scanner sc = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--------- Main Menu ---------");
            System.out.println("Are you a: ");
            System.out.println("1. Customer");
            System.out.println("2. System Administrator");
            System.out.println("3. Exit");
            System.out.print("Input 1-3 (or type EXIT to quit): ");
            String choice = sc.nextLine().trim();

            if (choice.equalsIgnoreCase("EXIT") || choice.equals("3")) {
                logger.add("Program exiting by user command.");
                logger.saveToFile("log.txt");
                saveUpdatedEvents("EventListPA2_updated.csv");
                saveUpdatedCustomers("CustomerListPA2_updated.csv");
                System.out.println("Exiting. Updated files written (EventListPA2_updated.csv, CustomerListPA2_updated.csv, log.txt).");
                running = false;
                continue;
            }

            switch (choice) {
                case "1": customerFlow(sc); break;
                case "2": adminFlow(sc); break;
                default:
                    System.out.println("Invalid choice");
            }
        }

        sc.close();
    }

    private static void loadCustomers(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (first) { first = false; continue; } // skip header
                if (line.isEmpty()) continue;
                String[] p = splitCsv(line);
                if (p.length < 8) {
                    System.out.println("Skipping invalid customer line: " + line);
                    continue;
                }
                Customer c = new Customer(
                    Integer.parseInt(p[0].trim()),
                    p[1].trim(),
                    p[2].trim(),
                    Double.parseDouble(p[3].trim()),
                    Integer.parseInt(p[4].trim()),
                    Boolean.parseBoolean(p[5].trim()),
                    p[6].trim(),
                    p[7].trim()
                );
                customers.add(c);
            }
            System.out.println("Loaded " + customers.size() + " customers");
        } catch (IOException e) {
            System.out.println("Error reading customers: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error parsing customers: " + e.getMessage());
        }
    }

    private static void loadEvents(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                if (first) { first = false; continue; }
                if (line.trim().isEmpty()) continue;
                String[] p = splitCsv(line);
                if (p.length < 23) {
                    System.out.println("Skipping invalid event line (expected 23 cols): " + line);
                    continue;
                }
                Event e = EventFactory.createEventFromCSV(p);
                if (e != null) events.add(e);
            }
            System.out.println("Loaded " + events.size() + " events");
        } catch (IOException e) {
            System.out.println("Error reading events: " + e.getMessage());
        }
    }

    // CSV splitter handling quoted fields
    private static String[] splitCsv(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (c == '"') {
                inQuotes = !inQuotes;
                continue;
            }
            if (c == ',' && !inQuotes) {
                tokens.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(c);
            }
        }
        tokens.add(sb.toString());
        return tokens.toArray(new String[0]);
    }

    private static void customerFlow(Scanner sc) {
        loggedIn = null;
        System.out.println("Customer: do you want to login? (y/n)");
        String resp = sc.nextLine().trim().toLowerCase();
        if (resp.equals("y")) {
            login(sc);
            if (loggedIn == null) return;
            boolean active = true;
            while (active) {
                System.out.println("\n ------- Customer Menu -------");
                System.out.println("1. Browse Events");
                System.out.println("2. Purchase Tickets");
                System.out.println("3. Logout");
                System.out.print("Input 1 - 3: ");
                String choice = sc.nextLine();
                switch (choice) {
                    case "1" -> browseEvents();
                    case "2" -> purchaseTickets(sc);
                    case "3" -> { loggedIn = null; active = false; }
                    default -> System.out.println("Invalid input :(");
                }
            }
        } else {
            System.out.println("Returning to main menu.");
        }
    }

    private static void adminFlow(Scanner sc) {
        System.out.println("System Administrator - no login required.");
        boolean active = true;
        while (active) {
            System.out.println("\nA. Inquire event by ID");
            System.out.println("B. Inquire event by name");
            System.out.println("C. Print summary of all events");
            System.out.println("D. Return to main menu");
            System.out.print("Choice: ");
            String choice = sc.nextLine().trim().toUpperCase();
            switch (choice) {
                case "A":
                    System.out.print("What is the ID of the event? ");
                    try {
                        int id = Integer.parseInt(sc.nextLine().trim());
                        Event e = findEventById(id);
                        if (e == null) System.out.println("Event not found");
                        else {
                            System.out.println(e.fullEventReport());
                            logger.add("Admin inquired event by ID: " + id);
                        }
                    } catch (NumberFormatException ex) {
                        System.out.println("Invalid number");
                    }
                    break;
                case "B":
                    System.out.print("What is the name of the event? ");
                    String name = sc.nextLine().trim();
                    Event e = findEventByName(name);
                    if (e == null) System.out.println("Event not found");
                    else {
                        System.out.println(e.fullEventReport());
                        logger.add("Admin inquired event by name: " + name);
                    }
                    break;
                case "C":
                    for (Event ev : events) {
                        System.out.println(ev.fullEventReport());
                    }
                    logger.add("Admin printed summary of all events");
                    break;
                case "D":
                    active = false;
                    break;
                default:
                    System.out.println("Invalid choice");
            }
        }
    }

    private static void login(Scanner sc) {
        System.out.print("Username: ");
        String user = sc.nextLine().trim();
        System.out.print("Password: ");
        String pass = sc.nextLine().trim();

        for (Customer c : customers) {
            if (c.getUsername().equals(user) && c.getPassword().equals(pass)) {
                loggedIn = c;
                logger.add("Login successful: " + user);
                System.out.println("Welcome, " + c.getFirstName() + "!");
                return;
            }
        }
        logger.add("Failed login attempt: " + user);
        System.out.println("Incorrect Username or Password");
    }

    private static void browseEvents() {
        for (Event e : events) {
            System.out.println(e);
        }
    }

    private static void purchaseTickets(Scanner sc) {
        try {
            System.out.print("Enter Event ID: ");
            int id = Integer.parseInt(sc.nextLine().trim());
            Event chosen = findEventById(id);
            if (chosen == null) {
                System.out.println("Event not found :(");
                return;
            }
            System.out.println("Choose ticket type (VIP/ Gold/ Silver/ Bronze/ General): ");
            String type = sc.nextLine().trim();
            double price = chosen.priceForCategory(type);

            System.out.println("Enter quantity (1-6): ");
            int qty = Integer.parseInt(sc.nextLine().trim());
            if (qty < 1 || qty > 6) { System.out.println("Invalid quantity"); return; }

            int remaining = chosen.seatsRemainingCategory(type);
            if (qty > remaining) { System.out.println("Not enough seats remaining in this category"); return; }

            double total = price * qty;
            if (loggedIn.getMoneyAvailable() < total) {
                System.out.println("Insufficient funds");
                return;
            }

            boolean success = chosen.sellTickets(type, qty);
            if (!success) { System.out.println("Purchase failed"); return; }

            loggedIn.setMoneyAvailable(loggedIn.getMoneyAvailable() - total);
            loggedIn.incrementConcertsPurchased(qty);

            Invoice invoice = new Invoice(loggedIn, chosen, type, qty, total);
            logger.add("Purchase: " + invoice.toString());
            System.out.println("\n ------- Invoice -------");
            System.out.println(invoice);
        } catch (NumberFormatException ex) {
            System.out.println("Invalid input");
        } catch (Exception e) {
            System.out.println("Error purchasing: " + e.getMessage());
        }
    }

    private static Event findEventById(int id) {
        for (Event e : events) if (e.getEventId() == id) return e;
        return null;
    }
    private static Event findEventByName(String name) {
        for (Event e : events) if (e.getName().equalsIgnoreCase(name)) return e;
        return null;
    }

    private static void saveUpdatedEvents(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("Event ID,Event Type,Name,Date,Time,VIP Price,Gold Price,Silver Price,Bronze Price,General Admission Price,Venue Name,Pct Seats Unavailable,Venue Type,Capacity,Cost,VIP Pct,Gold Pct,Silver Pct,Bronze Pct,General Admission Pct,Reserved Extra Pct,Fireworks Planned,Fireworks Cost,VIP Seats Sold,Gold Seats Sold,Silver Seats Sold,Bronze Seats Sold,General Seats Sold,VIP Revenue,Gold Revenue,Silver Revenue,Bronze Revenue,General Revenue,Total Revenue,Expected Revenue,SellOutProfit,ActualProfit");
            bw.newLine();
            for (Event e : events) {
                String type = e.getClass().getSimpleName();
                String venueType = e.getVenue().getClass().getSimpleName();
                int capacity = e.getVenue().getCapacity();

                StringBuilder sb = new StringBuilder();
                sb.append(e.getEventId()).append(",");
                sb.append(type).append(",");
                sb.append(escapeCsv(e.getName())).append(",");
                sb.append(e.getDate()).append(",");
                sb.append(e.getTime()).append(",");
                sb.append(e.getVipPrice()).append(",");
                sb.append(e.getGoldPrice()).append(",");
                sb.append(e.getSilverPrice()).append(",");
                sb.append(e.getBronzePrice()).append(",");
                sb.append(e.getGeneralAdmissionPrice()).append(",");
                sb.append(escapeCsv(e.getVenue().getName())).append(",");
                sb.append("0").append(","); // original pct unavailable not tracked
                sb.append(venueType).append(",");
                sb.append(capacity).append(",");
                sb.append(e.getCost()).append(",");

                Map<String, Integer> alloc = e.getSeatsAllocated();
                double vipPct = percentOf(capacity, alloc.get("VIP"));
                double goldPct = percentOf(capacity, alloc.get("Gold"));
                double silverPct = percentOf(capacity, alloc.get("Silver"));
                double bronzePct = percentOf(capacity, alloc.get("Bronze"));
                double generalPct = percentOf(capacity, alloc.get("General"));
                sb.append(vipPct).append(",").append(goldPct).append(",").append(silverPct).append(",").append(bronzePct).append(",").append(generalPct).append(",");
                sb.append("0").append(","); // Reserved Extra Pct
                sb.append(e.isFireworksPlanned() ? "Yes" : "No").append(",");
                sb.append(e.getFireworksCost()).append(",");

                Map<String, Integer> sold = e.getSeatsSold();
                Map<String, Double> rev = e.getRevenuePerCategory();

                sb.append(sold.get("VIP")).append(",").append(sold.get("Gold")).append(",").append(sold.get("Silver")).append(",").append(sold.get("Bronze")).append(",").append(sold.get("General")).append(",");
                sb.append(rev.get("VIP")).append(",").append(rev.get("Gold")).append(",").append(rev.get("Silver")).append(",").append(rev.get("Bronze")).append(",").append(rev.get("General")).append(",");
                sb.append(e.totalRevenue()).append(",");
                sb.append(e.expectedRevenueSellOut()).append(",");
                sb.append((e.expectedRevenueSellOut() - e.getCost())).append(",");
                sb.append(e.currentProfit());

                bw.write(sb.toString());
                bw.newLine();
            }
            System.out.println("Events saved to " + filename);
        } catch (IOException ex) {
            System.out.println("Error saving events: " + ex.getMessage());
        }
    }

    private static void saveUpdatedCustomers(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            bw.write("ID,FirstName,LastName,MoneyAvailable,ConcertsPurchased,Membership,Username,Password");
            bw.newLine();
            for (Customer c : customers) {
                String line = String.join(",",
                    Integer.toString(c.getId()),
                    escapeCsv(c.getFirstName()),
                    escapeCsv(c.getLastName()),
                    Double.toString(c.getMoneyAvailable()),
                    Integer.toString(c.getConcertsPurchased()),
                    Boolean.toString(c.isMembership()),
                    escapeCsv(c.getUsername()),
                    escapeCsv(c.getPassword())
                );
                bw.write(line);
                bw.newLine();
            }
            System.out.println("Customers saved to " + filename);
        } catch (IOException e) {
            System.out.println("Error saving customers: " + e.getMessage());
        }
    }

    private static double percentOf(int capacity, int part) {
        if (capacity <= 0) return 0.0;
        return (100.0 * part) / capacity;
    }

    private static String escapeCsv(String s) {
        if (s.contains(",") || s.contains("\"")) {
            s = s.replace("\"", "\"\"");
            return "\"" + s + "\"";
        }
        return s;
    }
}
