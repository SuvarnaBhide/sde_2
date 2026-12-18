package entities;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Position {
    private int row;
    private int col;

    public boolean isValid() {
        return row >= 0 && row < 8 && col >= 0 && col < 8;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
    }

    @Override
    public boolean equals(Object obj) {
        if (!(obj instanceof Position p)) return false;
        return this.row == p.row && this.col == p.col;
    }

    @Override
    public String toString() {
        return (char) ('a' + col) + String.valueOf(row + 1);
    }

}