package com.dsa.arrays_hashmaps;

import java.util.HashSet;
import java.util.Set;

public class ValidSudoku {

    public boolean isValidSudoku(char[][] board) {
        Set<String> seen = new HashSet<>();

        for(int row = 0; row < 9; row++) {
            for(int col = 0; col < 9; col++) {
                char cell = board[row][col];
                if (cell == '.') continue;
                if (
                        !seen.add(cell + " in row" + row)
                        || !seen.add(cell + " in col " + col)
                        || !seen.add(cell + " in box " + (row/3) + "-" + (col/3))
                ) return false;
            }
        }
        return true;
    }

    void main() {
        char[][] board = new char[][]{{'5', '3', '.', '.', '7', '.', '.', '.', '.'},
                {'6', '.', '.', '1', '9', '5', '.', '.', '.'}, {'.', '9', '8', '.', '.', '.', '.', '6', '.'},
                {'8', '.', '.', '.', '6', '.', '.', '.', '3'}, {'4', '.', '.', '8', '.', '3', '.', '.', '1'},
                {'7', '.', '.', '.', '2', '.', '.', '.', '6'}, {'.', '6', '.', '.', '.', '.', '2', '8', '.'},
                {'.', '.', '.', '4', '1', '9', '.', '.', '5'}, {'.', '.', '.', '.', '8', '.', '.', '7', '9'}};

        System.out.println(isValidSudoku(board));
    }
}
