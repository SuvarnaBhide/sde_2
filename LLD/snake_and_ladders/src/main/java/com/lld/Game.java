package com.lld;

import java.util.Deque;
import java.util.LinkedList;

public class Game {
    Board board;
    Dice dice;
    Deque<Player> players = new LinkedList<>();
    Player winner;

    public Game() {
        init();
    }

    public void init() {
        board = new Board(10, 5, 4);
        dice = new Dice(1, 1, 6);
        winner = null;
        addPlayers();
    }

    private void addPlayers() {
        Player player1 = new Player(1, 0);
        Player player2 = new Player(2, 0);
        players.add(player1);
        players.add(player2);
    }

    public void start() {
        while(winner == null) {
            Player currPlayer = findAndGetCurrPlayer();
            System.out.printf("Player %d's turn. Current position: %d\n", currPlayer.id, currPlayer.currPos);

            int diceNumbers = dice.roll();
            int newPos = currPlayer.currPos + diceNumbers;
            System.out.printf("Player %d rolled %d. New position: %d\n", currPlayer.id, diceNumbers, newPos);

            newPos = jumpCheck(newPos);
            currPlayer.currPos = newPos;
            System.out.printf("Player %d final position: %d\n\n", currPlayer.id, newPos);

            if (newPos >= board.size) {
                winner = currPlayer;
            }

        }
        System.out.println("Winner is: " + winner.id);
    }

    private Player findAndGetCurrPlayer() {
        Player currPlayer = players.removeFirst();
        players.addLast(currPlayer);
        return currPlayer;
    }

    private int jumpCheck(int newPos) {
        if (newPos >= board.size) return newPos;

        Cell cell = board.getCell(newPos);
        if (cell.jump == null) return newPos;
        if (newPos == cell.jump.startPos) {
            System.out.printf("%s encountered. Jumping from %d to %d\n", cell.jump.type.name(), cell.jump.startPos, cell.jump.endPos);
            return cell.jump.endPos;
        }

        return newPos;
    }
}
