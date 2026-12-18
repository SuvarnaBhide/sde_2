package entities;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Booking {
    UUID id;
    User user;
    Show show;
    List<Integer> seatIds;
    Payment payment;
}
