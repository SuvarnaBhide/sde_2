package bill;

import reservation.Reservation;

public interface BillingStrategy {
    Bill generate(Reservation reservation);
}
