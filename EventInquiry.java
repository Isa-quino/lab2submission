public interface EventInquiry {
    String fullEventReport();
    int seatsRemainingTotal();
    int seatsRemainingCategory(String category);
    double revenueForCategory(String category);
    double totalRevenue();
    double expectedRevenueSellOut();
    double currentProfit();
}
