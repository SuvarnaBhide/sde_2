package entities.pieces;

import entities.Board;
import entities.Cell;
import entities.Piece;
import enums.PieceColor;
import enums.PieceType;

public class King extends Piece {

    public King(PieceColor color) {
        super(color, PieceType.KING);
    }

    @Override
    public boolean canMove(Board board, Cell start, Cell end) {
        if (!super.canMove(board, start, end)) return false;
        int rowDiff = super.getRowDiff(start, end);
        int colDiff = super.getColDiff(start, end);
        return rowDiff <= 1 && colDiff <= 1;
    }
}
