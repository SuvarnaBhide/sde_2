package entities.pieces;

import entities.Board;
import entities.Cell;
import entities.Piece;
import entities.Position;
import enums.PieceColor;
import enums.PieceType;

public class Pawn extends Piece {
    public Pawn(PieceColor color) {
        super(color, PieceType.PAWN);
    }

    @Override
    public boolean canMove(Board board, Cell start, Cell end) {
        if (start.equals(end)) return false;

        // If the target cell has piece of same colour
        // , then it is invalid move
        if (end.getPiece() != null && end.getPiece().getColor() == start.getPiece().getColor()) return false;

        int direction = this.getColor() == PieceColor.WHITE ? 1 : -1;

        int rowDiff = Math.abs(end.getPosition().getRow() - start.getPosition().getRow());
        int colDiff = Math.abs(end.getPosition().getCol() - start.getPosition().getCol());

        // Move forward - 1 step
        if (colDiff == 0 && rowDiff == 1) {
            return board.getCell(end.getPosition()).getPiece() == null;
        }

        // First move - 2 steps
        if (colDiff == 0 && !hasMovedBefore(start) && rowDiff == 2) {
            Position intermediate = new Position(start.getPosition().getRow() + direction, start.getPosition().getCol());
            return board.getCell(intermediate).getPiece() == null && board.getCell(end.getPosition()).getPiece() == null;
        }

        // Capture - diagonal
        if (colDiff == 1 && rowDiff == 1) {
            Piece targetPiece = board.getCell(end.getPosition()).getPiece();
            return targetPiece != null && targetPiece.getColor() != start.getPiece().getColor();
        }
        return false;
    }

    private boolean hasMovedBefore(Cell start) {
        return start.getPosition().getRow() != 1 && start.getPosition().getRow() != 6;
    }
}
