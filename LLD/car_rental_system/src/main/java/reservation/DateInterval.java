package reservation;

import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;

@RequiredArgsConstructor
@Data
public class DateInterval {
    private final LocalDate from;
    private final LocalDate to;

    public boolean overlaps(DateInterval other) {
        if (this.to.isBefore(other.from)) return true;
        return this.from.isAfter(other.to);
    }
}