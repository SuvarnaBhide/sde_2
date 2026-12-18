package entities;

import enums.PaymentStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
public class Payment {
    UUID id;
    PaymentStatus status;
    double amount;
    boolean isPaid;

    public Payment(double amount) {
        id = UUID.randomUUID();
        status = PaymentStatus.PENDING;
        this.amount = amount;
        isPaid = false;
    }

    public Payment pay() {
        status = PaymentStatus.SUCCESS;
        isPaid = true;
        return this;
    }
}
