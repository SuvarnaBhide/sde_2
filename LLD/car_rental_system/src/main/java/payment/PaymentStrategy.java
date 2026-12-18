package payment;


import bill.Bill;

public interface PaymentStrategy {
    Payment pay(Bill bill, double paymentAmount);
}

