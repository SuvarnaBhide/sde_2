package payment;

import bill.Bill;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@AllArgsConstructor
@Data
public class PaymentManager {

    private PaymentStrategy paymentStrategy;
    private final Map<Integer, Payment> payments = new ConcurrentHashMap<>();

    public Payment pay(Bill bill, double amount) {
        Payment payment = paymentStrategy.pay(bill, amount);
        payments.put(payment.getPaymentId(), payment);
        return payment;
    }

    public List<Payment> getPaymentsForBill(int billId) {
        return payments.values().stream()
                .filter(p -> p.getBillId() == billId)
                .toList();
    }

    public Optional<Payment> getPayment(int paymentId) {
        return Optional.ofNullable(payments.get(paymentId));
    }
}
