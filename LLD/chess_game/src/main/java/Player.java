import enums.PieceColor;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Player {
    private String name;
    private PieceColor playingSide;

    @Override
    public String toString() {
        return name;
    }
}
