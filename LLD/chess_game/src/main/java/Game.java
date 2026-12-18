import entities.Board;
import entities.Cell;
import entities.Piece;
import entities.Position;
import entities.pieces.King;
import enums.GameStatus;
import enums.PieceColor;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Game {
    Player p1, p2;
    Board board;
    Player currPlayer;
    GameStatus status;
    List<Move> movesHistory;

    public Game(Player p1, Player p2) {
        this.p1 = p1;
        this.p2 = p2;
        this.board = new Board();
        if (p1.getPlayingSide().equals(PieceColor.WHITE))
            this.currPlayer = p1;
        else
            this.currPlayer = p2;
        this.status = GameStatus.IN_PROGRESS;
        this.movesHistory = new ArrayList<>();
    }

    public boolean playMove(Player player, Position start, Position end) {
        Cell startCell = board.getCell(start), endCell = board.getCell(end);
        Move move = new Move(player, startCell, endCell);
        return makeMove(move, player);
    }

    private boolean makeMove(Move move, Player player) {
        Piece startPiece = move.getStart().getPiece();
        Piece endPiece = move.getEnd().getPiece();

        if (startPiece == null) return false;
        if (startPiece.getColor() != player.getPlayingSide()) return false;
        if (!startPiece.canMove(board, move.getStart(), move.getEnd())) return false;

        if (endPiece != null) {
            endPiece.setKilled(true);
            move.setPieceKilled(endPiece);
        }

        move.setPieceMoved(startPiece);
        move.getEnd().setPiece(startPiece);
        move.getStart().setPiece(null);

        this.movesHistory.add(move);

        if (endPiece instanceof King) {
            System.out.println("\n===>>> Its a Checkmate!!!");
            if (player.getPlayingSide() == PieceColor.WHITE) {
                this.setStatus(GameStatus.WHITE_WIN);
                System.out.println("===>>> Game Status: " + this.getStatus());
            } else {
                this.setStatus(GameStatus.BLACK_WIN);
                System.out.println("===>>> Game Status: " + this.getStatus());
            }
        }

        currPlayer = currPlayer == p1 ? p2 : p1;

        return true;
    }


    public void displayMovesHistory() {
        for (Move move : movesHistory) {
            System.out.println(move);
        }
    }

    public void display() {
        System.out.println("\nCurrent turn: " + currPlayer);
        System.out.println("Game status: " + status);
    }
}
