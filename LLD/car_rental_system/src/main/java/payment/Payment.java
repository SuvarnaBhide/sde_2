package payment;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.Date;

@AllArgsConstructor
@Data
public class Payment {
    private final int paymentId;
    private final int billId;
    private final double amountPaid;
    private final PaymentMode paymentMode;
    private final Date paymentDate;
}
