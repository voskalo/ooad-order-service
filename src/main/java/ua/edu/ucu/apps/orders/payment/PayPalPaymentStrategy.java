package ua.edu.ucu.apps.orders.payment;

import java.util.regex.Pattern;

/** Pays through PayPal: the account must look like an e-mail address. */
public class PayPalPaymentStrategy implements Payment {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final String email;
    private double charged;

    public PayPalPaymentStrategy(String email) {
        this.email = email;
    }

    @Override
    public boolean pay(double amount) {
        if (amount <= 0 || email == null || !EMAIL.matcher(email).matches()) {
            return false;
        }
        charged += amount;
        return true;
    }

    public double getCharged() {
        return charged;
    }
}
