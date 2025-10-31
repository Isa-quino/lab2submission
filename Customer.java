public class Customer {
    private int id;
    private String firstName;
    private String lastName;
    private double moneyAvailable;
    private int concertsPurchased;
    private boolean membership;
    private String username;
    private String password;

    public Customer(int id, String firstName, String lastName, double moneyAvailable,
                    int concertsPurchased, boolean membership, String username, String password) {
        this.id = id;
        this.firstName = firstName;
        this.lastName = lastName;
        this.moneyAvailable = moneyAvailable;
        this.concertsPurchased = concertsPurchased;
        this.membership = membership;
        this.username = username;
        this.password = password;
    }

    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public double getMoneyAvailable() { return moneyAvailable; }
    public int getConcertsPurchased() { return concertsPurchased; }
    public boolean isMembership() { return membership; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }

    public void setMoneyAvailable(double moneyAvailable) { this.moneyAvailable = moneyAvailable; }

    public void incrementConcertsPurchased(int num) {
        this.concertsPurchased += num;
    }

    @Override
    public String toString() {
        return id + " - " + firstName + " " + lastName + " | $" + String.format("%.2f", moneyAvailable) + " | Membership: " + membership;
    }

    // setters (kept for completeness)
    public void setId(int id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setMembership(boolean membership) { this.membership = membership; }
    public void setUsername(String username) { this.username = username; }
    public void setPassword(String password) { this.password = password; }
}