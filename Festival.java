import java.util.Map;

public class Festival extends Event {
    public Festival(int eventId, String name, String date, String time,
                    double vipPrice, double goldPrice, double silverPrice, double bronzePrice,
                    double generalAdmissionPrice, Venue venue, double cost,
                    boolean fireworksPlanned, double fireworksCost, Map<String, Double> seatPercentages) {
        super(eventId, name, date, time, vipPrice, goldPrice, silverPrice, bronzePrice,
              generalAdmissionPrice, venue, cost, fireworksPlanned, fireworksCost, seatPercentages);
    }
}
