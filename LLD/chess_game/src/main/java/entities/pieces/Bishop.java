package entities.pieces;

import entities.Board;
import entities.Cell;
import entities.Piece;
import enums.PieceColor;
import enums.PieceType;

public class Bishop extends Piece {
    public Bishop(PieceColor color) {
        super(color, PieceType.BISHOP);
    }

    @Override
    public boolean canMove(Board board, Cell start, Cell end) {
        if (!super.canMove(board, start, end)) return false;
        int rowDiff = getRowDiff(start, end);
        int colDiff = getColDiff(start, end);
        if (rowDiff != colDiff) return false;
        return isPathClear(board, start, end);
    }
}
