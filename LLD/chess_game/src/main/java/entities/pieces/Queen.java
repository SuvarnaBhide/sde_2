package entities.pieces;

import entities.Board;
import entities.Cell;
import entities.Piece;
import enums.PieceColor;
import enums.PieceType;

public class Queen extends Piece {
    public Queen(PieceColor color) {
        super(color, PieceType.QUEEN);
    }

    @Override
    public boolean canMove(Board board, Cell start, Cell end) {
        if (!super.canMove(board, start, end)) return false;
        int rowDiff = getRowDiff(start, end);
        int colDiff = getColDiff(start, end);
        return (rowDiff == 0 || colDiff == 0 || rowDiff == colDiff) && isPathClear(board, start, end);
    }
}
