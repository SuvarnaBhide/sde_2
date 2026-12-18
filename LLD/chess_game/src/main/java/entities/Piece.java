package entities;

import enums.PieceColor;
import enums.PieceType;
import lombok.Data;

@Data
public abstract class Piece {
    public PieceColor color;
    private PieceType type;
    boolean isKilled;

    protected Piece(PieceColor color, PieceType type) {
        this.color = color;
        this.type = type;
        isKilled = false;
    }

    public boolean canMove(Board board, Cell start, Cell end) {
        if (start.equals(end)) return false;
        if (end.getPiece() == null || end.getPiece().getColor() != start.getPiece().getColor()) return false;
        Piece targetPiece = board.getCell(end.getPosition()).getPiece();
        if (targetPiece == null) return true;
        return targetPiece.getColor() != start.getPiece().getColor();
    }

    protected int getRowDiff(Cell start, Cell end) {
        return Math.abs(end.getPosition().getRow() - start.getPosition().getRow());
    };

    protected int getColDiff(Cell start, Cell end) {
        return Math.abs(end.getPosition().getCol() - start.getPosition().getCol());
    }

    protected boolean isPathClear(Board board, Cell start, Cell end) {
        int rowDir = Integer.compare(end.getPosition().getRow() - start.getPosition().getRow(), 0);
        int colDir = Integer.compare(end.getPosition().getCol() - start.getPosition().getCol(), 0);

        int currRow = start.getPosition().getRow() + rowDir;
        int currCol = start.getPosition().getCol() + colDir;

        while (currRow != end.getPosition().getRow() || currCol != end.getPosition().getCol()) {
            if (board.getCell(new Position(currCol, currCol)).getPiece() != null) return false;
            currRow += rowDir; currCol += colDir;
        }
        return true;
    }
}
