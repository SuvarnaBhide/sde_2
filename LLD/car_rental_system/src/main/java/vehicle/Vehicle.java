package vehicle;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Vehicle {
    int id;
    String number;
    VehicleType type;
    VehicleStatus status;
    double dailyRentCost;
}
