package com.lld;

public class Snake extends Jump {
    Snake(int startPos, int endPos) {
        // startPos > endPos , if it's not, simply swap the values
        super(JumpType.SNAKE, Math.max(startPos, endPos), Math.min(startPos, endPos));
    }
}
