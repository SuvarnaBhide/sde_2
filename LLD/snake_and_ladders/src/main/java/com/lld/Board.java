package com.lld;

import java.util.concurrent.ThreadLocalRandom;

public class Board {
    Cell[][] cells;
    int size;

    Board(int boardSize, int totalSnakes, int totalLadders) {
        this.size = (int) Math.pow(boardSize, 2);
        initCells(boardSize);
        addSnakesLadders(cells, totalSnakes, totalLadders);
    }

    void initCells(int boardSize) {
        cells = new Cell[boardSize][boardSize];

        for(int i = 0; i < boardSize; i++) {
            for(int j = 0; j < boardSize; j++) {
                Cell currCell = new Cell();
                cells[i][j] = currCell;
            }
        }
    }
    void addSnakesLadders(Cell[][] cells, int totalSnakes, int totalLadders) {
        while(totalSnakes-- > 0) {
            int snakeEnd1 = ThreadLocalRandom.current().nextInt(1,cells.length*cells.length-1);
            int snakeEnd2 = ThreadLocalRandom.current().nextInt(1,cells.length*cells.length-1);
            Snake snake = new Snake(snakeEnd1, snakeEnd2);

            Cell cell = getCell(snake.startPos);
            cell.jump = snake;
        }

        while(totalLadders-- > 0) {
            int ladderEnd1 = ThreadLocalRandom.current().nextInt(1,cells.length*cells.length-1);
            int ladderEnd2 = ThreadLocalRandom.current().nextInt(1,cells.length*cells.length-1);
            Ladder ladder = new Ladder(ladderEnd1, ladderEnd2);

            Cell cell = getCell(ladder.startPos);
            cell.jump = ladder;
        }
    };

    Cell getCell(int playerPos) {
        int row = playerPos / cells.length;
        int col = playerPos % cells.length;
        return cells[row][col];
    }
}
