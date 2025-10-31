import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.util.Locale;

public class Invoice {
    private Customer customer;
    private Event event;
    private String ticketType;
    private int quantity;
    private double totalPrice;
    private LocalDateTime timestamp;

    public Invoice(Customer customer, Event event, String ticketType, int quantity, double totalPrice) {
        this.customer = customer;
        this.event = event;
        this.ticketType = ticketType;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.timestamp = LocalDateTime.now();
    }

    @Override
    public String toString() {
        NumberFormat nf = NumberFormat.getCurrencyInstance(Locale.US);
        return "Invoice for " + customer.getFirstName() + " " + customer.getLastName() +
               "\nEvent: " + event.getName() +
               "\nTickets: " + quantity + " x " + ticketType +
               "\nTotal: " + nf.format(totalPrice) +
               "\nDate: " + timestamp;
    }
}
