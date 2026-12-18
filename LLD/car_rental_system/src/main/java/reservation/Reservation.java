package reservation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.Date;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class Reservation {
    int id;
    int vehicleId;
    int userId;
    LocalDate bookedFrom;
    LocalDate bookTill;
    ReservationType type;
    ReservationStatus status;
}
