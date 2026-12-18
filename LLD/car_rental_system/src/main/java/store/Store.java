package store;

import bill.Bill;
import bill.BillManager;
import bill.BillingStrategy;
import bill.DailyBillingStrategy;
import lombok.AllArgsConstructor;
import lombok.Data;
import payment.Payment;
import payment.PaymentManager;
import payment.PaymentStrategy;
import payment.UPIPaymentStrategy;
import reservation.Reservation;
import reservation.ReservationManager;
import reservation.ReservationType;
import vehicle.Vehicle;
import vehicle.VehicleInventoryManager;
import vehicle.VehicleType;

import java.time.LocalDate;
import java.util.List;

@Data
@AllArgsConstructor
public class Store {

    private final int storeId;
    private final Location location;

    private final VehicleInventoryManager inventory;
    private final ReservationManager reservationManager;
    private final BillManager billManager;
    private final PaymentManager paymentManager;

    public Store(int storeId, Location location) {
        this.storeId = storeId;
        this.location = location;
        this.inventory = new VehicleInventoryManager();
        this.billManager = new BillManager(new DailyBillingStrategy(inventory)); //default
        this.paymentManager = new PaymentManager(new UPIPaymentStrategy()); //default
        this.reservationManager = new ReservationManager(inventory);
    }

    // ----------------- Search Vehicles --------------------

    public List<Vehicle> getVehicles(VehicleType type, LocalDate from, LocalDate to) {
        return inventory.getAvailableVehicles(type, from, to);
    }

    // ----------------- Create Reservation -----------------
    public Reservation createReservation(int vehicleId, User user, LocalDate from, LocalDate to,
                                         ReservationType type) {
        return reservationManager.createReservation(vehicleId, user, from, to, type);
    }

    // ----------------- Update Reservation -----------------

    public void cancelReservation(int reservationId) {
        reservationManager.cancelReservation(reservationId);
    }

    public void startTrip(int reservationId) {
        reservationManager.startTrip(reservationId);
    }

    public void completeTrip(int reservationId) {
        reservationManager.completeTrip(reservationId);
    }

    // ----------------- Billing & Payment ------------------

    public Bill generateBill(int reservationId, BillingStrategy billingStrategy) {
        Reservation r = reservationManager.findById(reservationId);
        billManager.setBillingStrategy(billingStrategy);
        return billManager.generate(r);
    }

    public Payment pay(Bill bill, PaymentStrategy paymentStrategy, double paymentAmount) {
        paymentManager.setPaymentStrategy(paymentStrategy);
        Payment payment = paymentManager.pay(bill, paymentAmount);
        if (!bill.isBillPaid()) throw new RuntimeException("Payment failed");
        reservationManager.remove(bill.getReservationId());
        return payment;
    }

}