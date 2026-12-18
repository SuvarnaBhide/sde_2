package com.lld;

import com.lld.model.*;

import java.util.Deque;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;

public class TicTacToeGame {
    
    Deque<Player> players;
    Board board;
    
    public void initialize() {
        // 2 players
        players = new LinkedList<>();

        PlayingPieceX pieceX = new PlayingPieceX();
        Player player1 = new Player("Player 1", pieceX);
        players.add(player1);

        PlayingPieceO pieceO = new PlayingPieceO();
        Player player2 = new Player("Player 2", pieceO);
        players.add(player2);
        
        // board
        board = new Board(3);
    }
    
    public String start() {
        boolean winner = false;
        while(!winner) {
            Player curr = players.removeFirst();
            
            board.print();

            List<List<Integer>> freeCells = board.getFreeCells();
            if (freeCells.isEmpty()) {
               winner = true;
               continue;
            }
            
            System.out.print("Player: " + curr.name + " Enter row,col: ");
            Scanner input = new Scanner(System.in);
            String enteredPiece = input.nextLine();
            String[] indices = enteredPiece.split(",");
            int row = Integer.parseInt(indices[0]);
            int col = Integer.parseInt(indices[1]);
            
            boolean pieceAdded = board.addPiece(row, col, curr.piece);
            if (!pieceAdded) {
                System.out.println("position already occupied, pick another");
                players.addFirst(curr);
                continue;
            }
            
            players.addLast(curr);
            
            boolean isWinner = isWinner(row, col, curr.piece.type);
            if (isWinner) return curr.name;
        }
        return "TIE";
    }
    
    boolean isWinner(int row, int col, PieceType type) {
        boolean rowMatch = true;
        boolean columnMatch = true;
        boolean diagonalMatch = true;
        boolean antiDiagonalMatch = true;

        //need to check in row
        for(int i=0;i<board.size;i++) {
            if (board.noMatch(row, i, type)) {
                rowMatch = false;
                break;
            }
        }

        //need to check in col
        for(int i=0;i<board.size;i++) {
            if(board.noMatch(i, col, type)) {
                columnMatch = false;
                break;
            }
        }

        //need to check diagonals
        for(int i=0, j=0; i<board.size;i++,j++) {
            if (board.noMatch(i, j, type)) {
                diagonalMatch = false;
                break;
            }
        }

        //need to check anti-diagonals
        for(int i=0, j=board.size-1; i<board.size;i++,j--) {
            if (board.noMatch(i, j, type)) {
                antiDiagonalMatch = false;
                break;
            }
        }

        return rowMatch || columnMatch || diagonalMatch || antiDiagonalMatch;
    }
    
    static void main() {
        TicTacToeGame game = new TicTacToeGame();
        game.initialize();
        System.out.print("Winner is: " + game.start());
    }
}
