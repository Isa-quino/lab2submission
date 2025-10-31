import java.text.NumberFormat;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public abstract class Event implements EventInquiry {
    private int eventId;
    private String name;
    private String date;
    private String time;
    private double vipPrice;
    private double goldPrice;
    private double silverPrice;
    private double bronzePrice;
    private double generalAdmissionPrice;
    private Venue venue;
    private double cost;
    private boolean fireworksPlanned;
    private double fireworksCost;

    protected Map<String, Integer> seatsAllocated = new LinkedHashMap<>();
    protected Map<String, Integer> seatsSold = new LinkedHashMap<>();
    protected Map<String, Double> revenuePerCategory = new LinkedHashMap<>();

    protected static final String VIP = "VIP";
    protected static final String GOLD = "Gold";
    protected static final String SILVER = "Silver";
    protected static final String BRONZE = "Bronze";
    protected static final String GENERAL = "General";

    public Event(int eventId, String name, String date, String time,
                 double vipPrice, double goldPrice, double silverPrice, double bronzePrice,
                 double generalAdmissionPrice, Venue venue, double cost,
                 boolean fireworksPlanned, double fireworksCost,
                 Map<String, Double> seatPercentages) {

        this.eventId = eventId;
        this.name = name;
        this.date = date;
        this.time = time;
        this.vipPrice = vipPrice;
        this.goldPrice = goldPrice;
        this.silverPrice = silverPrice;
        this.bronzePrice = bronzePrice;
        this.generalAdmissionPrice = generalAdmissionPrice;
        this.venue = venue;
        this.cost = cost;
        this.fireworksPlanned = fireworksPlanned;
        this.fireworksCost = fireworksCost;

        // initialize maps
        for (String cat : new String[] { VIP, GOLD, SILVER, BRONZE, GENERAL }) {
            seatsAllocated.put(cat, 0);
            seatsSold.put(cat, 0);
            revenuePerCategory.put(cat, 0.0);
        }

        allocateSeatsByPercent(seatPercentages);
    }

    private void allocateSeatsByPercent(Map<String, Double> seatPercentages) {
        int capacity = venue.getCapacity();
        int totalAllocated = 0;

        for (String cat : seatPercentages.keySet()) {
            int seats = (int) Math.round(capacity * (seatPercentages.get(cat) / 100.0));
            seatsAllocated.put(cat, seats);
            totalAllocated += seats;
        }

        int diff = capacity - totalAllocated;
        if (diff != 0) {
            seatsAllocated.put(GENERAL, seatsAllocated.get(GENERAL) + diff);
        }
    }

    public synchronized boolean sellTickets(String category, int qty) {
        category = normalizeCategory(category);
        if (!seatsAllocated.containsKey(category)) return false;
        int available = seatsAllocated.get(category) - seatsSold.get(category);
        if (qty <= 0 || qty > available) return false;

        seatsSold.put(category, seatsSold.get(category) + qty);
        double price = priceForCategory(category);
        revenuePerCategory.put(category, revenuePerCategory.get(category) + price * qty);
        return true;
    }

    public double priceForCategory(String category) {
        category = normalizeCategory(category);
        return switch (category) {
            case VIP -> vipPrice;
            case GOLD -> goldPrice;
            case SILVER -> silverPrice;
            case BRONZE -> bronzePrice;
            default -> generalAdmissionPrice;
        };
    }

    private String normalizeCategory(String c) {
        c = c.trim().toLowerCase();
        return switch (c) {
            case "vip" -> VIP;
            case "gold" -> GOLD;
            case "silver" -> SILVER;
            case "bronze" -> BRONZE;
            default -> GENERAL;
        };
    }

    @Override
    public String fullEventReport() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
        StringBuilder sb = new StringBuilder();
        sb.append("=====================\n");
        sb.append("Event ID: ").append(eventId).append("\n");
        sb.append(name).append("\n");
        sb.append(date).append("\n");
        sb.append(time).append("\n");
        sb.append("Type: ").append(this.getClass().getSimpleName()).append("\n");
        sb.append("Event Capacity: ").append(venue.getCapacity()).append("\n");
        sb.append("Fireworks Planned: ").append(fireworksPlanned ? "Yes" : "No").append("\n");
        sb.append("Event Cost: ").append(nf.format(cost)).append("\n");

        int totalSold = seatsSold.values().stream().mapToInt(Integer::intValue).sum();
        sb.append("Total Seats sold: ").append(totalSold).append("\n");
        for (String cat : seatsAllocated.keySet()) {
            sb.append("Total ").append(cat).append(" Seats Sold: ").append(seatsSold.get(cat)).append("\n");
        }
        for (String cat : seatsAllocated.keySet()) {
            sb.append("Total revenue for ").append(cat).append(" tickets: ").append(nf.format(revenuePerCategory.get(cat))).append("\n");
        }
        sb.append("Total revenue for all tickets: ").append(nf.format(totalRevenue())).append("\n");
        sb.append("Expected revenue (Sell Out): ").append(nf.format(expectedRevenueSellOut())).append("\n");
        sb.append("Actual profit: ").append(nf.format(currentProfit())).append("\n");
        sb.append("=====================\n");
        return sb.toString();
    }

    @Override
    public int seatsRemainingTotal() {
        int sold = seatsSold.values().stream().mapToInt(Integer::intValue).sum();
        return venue.getCapacity() - sold;
    }

    @Override
    public int seatsRemainingCategory(String category) {
        category = normalizeCategory(category);
        return seatsAllocated.get(category) - seatsSold.get(category);
    }

    @Override
    public double revenueForCategory(String category) {
        category = normalizeCategory(category);
        return revenuePerCategory.get(category);
    }

    @Override
    public double totalRevenue() {
        return revenuePerCategory.values().stream().mapToDouble(Double::doubleValue).sum();
    }

    @Override
    public double expectedRevenueSellOut() {
        double total = 0.0;
        for (String cat : seatsAllocated.keySet()) {
            int seats = seatsAllocated.get(cat);
            total += seats * priceForCategory(cat);
        }
        if (fireworksPlanned) total -= fireworksCost;
        return total;
    }

    @Override
    public double currentProfit() {
        return totalRevenue() - cost - (fireworksPlanned ? fireworksCost : 0.0);
    }

    public int getEventId() { return eventId; }
    public String getName() { return name; }
    public String getDate() { return date; }
    public String getTime() { return time; }
    public Venue getVenue() { return venue; }
    public double getCost() { return cost; }
    public boolean isFireworksPlanned() { return fireworksPlanned; }
    public double getFireworksCost() { return fireworksCost; }

    @Override
    public String toString() {
        return "Event ID: " + eventId + " | " + name + " | " + date + " at " + time + " | Venue: " + venue;
    }

    public Map<String, Integer> getSeatsAllocated() { return seatsAllocated; }
    public Map<String, Integer> getSeatsSold() { return seatsSold; }
    public Map<String, Double> getRevenuePerCategory() { return revenuePerCategory; }

    public double getVipPrice() { return vipPrice; }
    public double getGoldPrice() { return goldPrice; }
    public double getSilverPrice() { return silverPrice; }
    public double getBronzePrice() { return bronzePrice; }
    public double getGeneralAdmissionPrice() { return generalAdmissionPrice; }
}
