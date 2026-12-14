public class Ride {

    public static void main(String[] args) {
        BusCard aruzhan = new BusCard("Aruzhan", 250);
        BusCard dias = new BusCard("Dias");
        BusCard madina = new BusCard("Madina", 1000);
        BusCard[] passengers = {aruzhan, dias, madina};

        title("08:00  Bus 10 arrives. Fare: " + BusCard.FARE + " tg");
        for (BusCard card : passengers) {
            boolean ok = card.pay();
            showPay(card, ok);
        }

        title("08:05  Dias tops up 500 tg and tries again");
        showTopUp(dias, 500, dias.topUp(500));
        showPay(dias, dias.pay());

        title("13:00  Aruzhan rides two more times");
        showPay(aruzhan, aruzhan.pay());
        showPay(aruzhan, aruzhan.pay());

        title("18:00  Somebody tries to cheat the card");
        showTopUp(madina, -1000, madina.topUp(-1000));
        showTopUp(madina, 50000, madina.topUp(50000));

        title("22:00  End of the day");
        for (BusCard card : passengers) {
            System.out.println("  " + card);
        }

        runChecks();
    }

    static void title(String text) {
        System.out.println();
        System.out.println(paint(text, "1;38;5;45"));
    }

    static void showPay(BusCard card, boolean ok) {
        String name = pad(String.valueOf(card.getOwner()), 9);
        if (ok) {
            System.out.println("  " + name + paint(" OK ", "1;30;48;5;48") + "  -" + BusCard.FARE + " tg   balance " + card.getBalance());
        } else {
            System.out.println("  " + name + paint(" DECLINED ", "1;37;48;5;160") + "  not enough money, balance " + card.getBalance());
        }
    }

    static void showTopUp(BusCard card, int amount, boolean ok) {
        String name = pad(String.valueOf(card.getOwner()), 9);
        if (ok) {
            System.out.println("  " + name + paint(" TOP UP ", "1;30;48;5;81") + "  +" + amount + " tg   balance " + card.getBalance());
        } else {
            System.out.println("  " + name + paint(" REFUSED ", "1;37;48;5;160") + "  topUp(" + amount + ") is not allowed, balance " + card.getBalance());
        }
    }

    static String pad(String s, int n) {
        while (s.length() < n) {
            s = s + " ";
        }
        return s;
    }

    static final boolean COLOR = true;

    static String paint(String text, String code) {
        if (!COLOR) {
            return text;
        }
        return "\u001B[" + code + "m" + text + "\u001B[0m";
    }

    static int passed = 0;
    static int failed = 0;

    static void check(String name, boolean ok, String hint) {
        if (ok) {
            passed++;
            System.out.println("  [OK]   " + name);
        } else {
            failed++;
            System.out.println("  [FAIL] " + name + "  ->  " + hint);
        }
    }

    static void runChecks() {
        title("CHECKS");
        try {
            BusCard a = new BusCard("Aruzhan");
            check("new BusCard(\"Aruzhan\"): owner Aruzhan, 0 tg, 0 trips",
                    "Aruzhan".equals(a.getOwner()) && a.getBalance() == 0 && a.getTrips() == 0,
                    "constructor 1: this.owner = owner; balance and trips start at 0");

            BusCard b = new BusCard("Dias", 500);
            BusCard neg = new BusCard("Neg", -300);
            BusCard big = new BusCard("Big", 99999);
            check("new BusCard(\"Dias\", 500): 500 tg; negative start becomes 0; too much becomes MAX_BALANCE",
                    b.getBalance() == 500 && "Dias".equals(b.getOwner()) && neg.getBalance() == 0
                            && big.getBalance() == BusCard.MAX_BALANCE,
                    "constructor 2: check the balance with if before you save it");

            BusCard c = new BusCard("C", 200);
            boolean r = c.topUp(300);
            check("topUp(300) adds 300 and returns true", r && c.getBalance() == 500,
                    "balance = balance + amount; return true;");

            BusCard d = new BusCard("D", 200);
            boolean r0 = d.topUp(0);
            boolean rn = d.topUp(-500);
            check("topUp refuses 0 and negative amounts", !r0 && !rn && d.getBalance() == 200,
                    "if (amount <= 0) return false; and do not change the balance");

            BusCard e = new BusCard("E", 19950);
            boolean over = e.topUp(100);
            boolean exact = e.topUp(50);
            check("topUp refuses to go above MAX_BALANCE, exactly MAX_BALANCE is fine",
                    !over && exact && e.getBalance() == BusCard.MAX_BALANCE,
                    "if (balance + amount > MAX_BALANCE) return false;");

            BusCard f = new BusCard("F", 250);
            boolean p = f.pay();
            check("pay() takes FARE, adds a trip, returns true", p && f.getBalance() == 150 && f.getTrips() == 1,
                    "balance = balance - FARE; trips++; return true;");

            BusCard g = new BusCard("G", 99);
            BusCard h = new BusCard("H", 100);
            boolean pg = g.pay();
            boolean ph = h.pay();
            check("pay() refuses with less than FARE, exactly FARE is enough",
                    !pg && g.getBalance() == 99 && g.getTrips() == 0 && ph && h.getBalance() == 0,
                    "if (balance < FARE) return false;");

            BusCard x = new BusCard("X", 500);
            BusCard y = new BusCard("Y", 100);
            x.pay();
            check("two cards keep their own balance and trips",
                    x.getBalance() == 400 && y.getBalance() == 100 && x.getTrips() == 1 && y.getTrips() == 0,
                    "fields must not be static: static means one value for all cards");

            BusCard s = new BusCard("Aruzhan", 380);
            s.setOwner("");
            s.setOwner(null);
            boolean keep = "Aruzhan".equals(s.getOwner());
            s.setOwner("Aru");
            check("setOwner ignores empty names; toString is \"Aru: 380 tg, trips: 0\"",
                    keep && "Aru".equals(s.getOwner()) && "Aru: 380 tg, trips: 0".equals(s.toString()),
                    "if (owner != null && !owner.isEmpty()); return owner + \": \" + balance + \" tg, trips: \" + trips;");
        } catch (Exception ex) {
            failed++;
            System.out.println("  [FAIL] your class crashed: " + ex);
        }
        System.out.println();
        System.out.println(passed + " passed, " + failed + " failed");
    }
}
