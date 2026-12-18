package bill;

import lombok.Data;
import lombok.RequiredArgsConstructor;
import reservation.Reservation;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@RequiredArgsConstructor
@Data
public class BillManager {
    private BillingStrategy billingStrategy;
    private final Map<Integer, Bill> bills = new ConcurrentHashMap<>();

    public BillManager(DailyBillingStrategy dailyBillingStrategy) {
        this.billingStrategy = dailyBillingStrategy;
    }

    public Bill generate(Reservation reservation) {
        Bill bill = billingStrategy.generate(reservation);
        bills.put(bill.getId(), bill);
        return bill;
    }
}

