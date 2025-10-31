import java.util.*;

public class EventFactory {
    public static Event createEventFromCSV(String[] p) {
        try {
            int id = Integer.parseInt(p[0].trim());
            String type = p[1].trim();
            String name = p[2].trim();
            String date = p[3].trim();
            String time = p[4].trim();

            double vip = Double.parseDouble(p[5].trim());
            double gold = Double.parseDouble(p[6].trim());
            double silver = Double.parseDouble(p[7].trim());
            double bronze = Double.parseDouble(p[8].trim());
            double general = Double.parseDouble(p[9].trim());

            String venueName = p[10].trim();
            double pctUnavailable = Double.parseDouble(p[11].trim());
            String venueType = p[12].trim();
            int capacity = Integer.parseInt(p[13].trim());
            double cost = Double.parseDouble(p[14].trim());

            double vipPct = Double.parseDouble(p[15].trim());
            double goldPct = Double.parseDouble(p[16].trim());
            double silverPct = Double.parseDouble(p[17].trim());
            double bronzePct = Double.parseDouble(p[18].trim());
            double generalPct = Double.parseDouble(p[19].trim());

            boolean fireworksPlanned = p[21].trim().equalsIgnoreCase("Yes");
            double fireworksCost = 0.0;
            try {
                fireworksCost = Double.parseDouble(p[22].trim());
            } catch (Exception ex) {
                fireworksCost = 0.0;
            }

            int effectiveCapacity = capacity - (int)Math.round(capacity * (pctUnavailable / 100.0));
            if (effectiveCapacity < 0) effectiveCapacity = 0;

            Venue venue = switch (venueType.toLowerCase()) {
                case "stadium" -> new Stadium(venueName, effectiveCapacity);
                case "arena" -> new Arena(venueName, effectiveCapacity);
                case "auditorium" -> new Auditorium(venueName, effectiveCapacity);
                default -> new OpenAir(venueName, effectiveCapacity);
            };

            Map<String, Double> seatPercentages = new LinkedHashMap<>();
            seatPercentages.put("VIP", vipPct);
            seatPercentages.put("Gold", goldPct);
            seatPercentages.put("Silver", silverPct);
            seatPercentages.put("Bronze", bronzePct);
            seatPercentages.put("General", generalPct);

            return switch (type.toLowerCase()) {
                case "sport" -> new Sport(id, name, date, time, vip, gold, silver, bronze, general, venue, cost, fireworksPlanned, fireworksCost, seatPercentages);
                case "concert" -> new Concert(id, name, date, time, vip, gold, silver, bronze, general, venue, cost, fireworksPlanned, fireworksCost, seatPercentages);
                case "festival" -> new Festival(id, name, date, time, vip, gold, silver, bronze, general, venue, cost, fireworksPlanned, fireworksCost, seatPercentages);
                default -> null;
            };
        } catch (Exception e) {
            System.out.println("Error parsing event CSV row: " + e.getMessage());
            return null;
        }
    }
}
