package store;

import lombok.AllArgsConstructor;
import lombok.Data;

@AllArgsConstructor
@Data
public class Location {
    int buildingNo;
    String area;
    String city;
    String state;
    String country;
    int pinCode;
}
