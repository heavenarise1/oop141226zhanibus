public class BusCard {

    public static final int FARE = 100;
    public static final int MAX_BALANCE = 20000;

    private static int cardsCreated = 0;

    private String owner;
    private int balance;
    private int trips;

    public BusCard(String owner) {
        this.owner = owner;
        this.balance = 0;
        this.trips = 0;
        cardsCreated++;
    }

    public BusCard(String owner, int balance) {
        this.owner = owner;
        if (balance < 0) {
            this.balance = 0;
        } else if (balance > MAX_BALANCE) {
            this.balance = MAX_BALANCE;
        } else {
            this.balance = balance;
        }
        this.trips = 0;
        cardsCreated++;
    }

    public static int getCardsCreated() {
        return cardsCreated;
    }

    public String getOwner() {
        return owner;
    }

    public int getBalance() {
        return balance;
    }

    public int getTrips() {
        return trips;
    }

    public void setOwner(String owner) {
        if (owner != null && !owner.isEmpty()) {
            this.owner = owner;
        }
    }

    public boolean topUp(int amount) {
        if (amount <= 0 || amount > MAX_BALANCE - balance) {
            return false;
        }
        balance += amount;
        return true;
    }

    public boolean pay() {
        if (balance < FARE) {
            return false;
        }
        balance -= FARE;
        trips++;
        return true;
    }

    public boolean transfer(BusCard other, int amount) {
        if (other == null || other == this || amount <= 0) {
            return false;
        }
        if (balance < amount) {
            return false;
        }
        if (amount > MAX_BALANCE - other.balance) {
            return false;
        }
        balance -= amount;
        other.balance += amount;
        return true;
    }

    @Override
    public String toString() {
        return owner + ": " + balance + " tg, trips: " + trips;
    }
}