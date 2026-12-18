import bill.Bill;
import bill.DailyBillingStrategy;
import payment.Payment;
import payment.UPIPaymentStrategy;
import reservation.Reservation;
import reservation.ReservationType;
import store.Location;
import store.Store;
import store.User;
import store.VehicleRentalSystem;
import vehicle.Vehicle;
import vehicle.VehicleStatus;
import vehicle.VehicleType;

void main() {

    IO.println("\n===== LLD: Car Rental System Demo =====");

    VehicleRentalSystem rentalSystem = new VehicleRentalSystem();

    // ---------------------------------------------------------
    // 1. Create Stores in System
    // ---------------------------------------------------------

    // Create a store1
    Location store1Location = new Location(45, "Area1", "City1", "State1", "India", 12345);
    Store store1 = new Store(1001, store1Location);
    rentalSystem.addStore(store1);

    // ---------------------------------------------------------
    // 2. Create Users in System
    // ---------------------------------------------------------

    // Create 2 users
    User user1 = new User(801, "SJ", "DL2022GDG556690");
    User user2 = new User(802, "DJ", "DL2017DHW9090765231");
    rentalSystem.addUser(user1);
    rentalSystem.addUser(user2);


    // ---------------------------------------------------------
    // 3. Add vehicles to store inventory
    // ---------------------------------------------------------
    Vehicle v1 = new Vehicle(1, "DL1234", VehicleType.FOUR_WHEELER, VehicleStatus.AVAILABLE, 1100);
    Vehicle v2 = new Vehicle(2, "DL5678", VehicleType.FOUR_WHEELER, VehicleStatus.AVAILABLE, 1400);
    store1.getInventory().addVehicle(v1);
    store1.getInventory().addVehicle(v2);


    // ---------------------------------------------------------
    // 4. User selects store and searches vehicles
    // ---------------------------------------------------------
    Store selectedStore = rentalSystem.getStore(1001);
    LocalDate fromDate = LocalDate.of(2025, 12, 5);
    LocalDate toDate = LocalDate.of(2025, 12, 7);
    IO.println("\nAvailable vehicles from " + fromDate + " to " + toDate + ":");

    for (Vehicle v : selectedStore.getVehicles(VehicleType.FOUR_WHEELER, fromDate, toDate)) {
        IO.println(" - " + v.getId() + ": " + v.getType());
    }


    // ---------------------------------------------------------
    // 5. User creates reservation
    // ---------------------------------------------------------
    IO.println("\nCreating reservation...");

    Reservation reservation = selectedStore.createReservation(
                    1,                // vehicle ID
                    user1,
                    fromDate,
                    toDate,
                    ReservationType.DAILY
            );

    IO.println("Reservation created with ID: " + reservation.getId());


    // ---------------------------------------------------------
    // 6. User starts the trip
    // ---------------------------------------------------------
    IO.println("\nStarting trip...");
    selectedStore.startTrip(reservation.getId());


    // ---------------------------------------------------------
    // 7. User submits the vehicle
    // ---------------------------------------------------------
    IO.println("Submitting vehicle...");
    selectedStore.completeTrip(reservation.getId());


    // ---------------------------------------------------------
    // 8. System generates the bill
    // ---------------------------------------------------------
    IO.println("\nGenerating bill...");
    Bill bill = selectedStore.generateBill(reservation.getId(), new DailyBillingStrategy(selectedStore.getInventory()));
    IO.println("Bill ID: " + bill.getId());
    IO.println("Bill Amount: " + bill.getTotalBillAmount());


    // ---------------------------------------------------------
    // 8. User makes payment
    // ---------------------------------------------------------
    IO.println("\nProcessing Payment...");

    Payment payment = selectedStore.pay(bill, new UPIPaymentStrategy(), bill.getTotalBillAmount());

    IO.println("\n===== PAYMENT RECEIPT =====");
    IO.println("Payment ID: " + payment.getPaymentId());
    IO.println("Paid Amount: " + payment.getAmountPaid());
    IO.println("Payment Mode: " + payment.getPaymentMode());
    IO.println("Payment Date: " + payment.getPaymentDate());
    IO.println("============================");
}