package com.lld;

public class Ladder extends Jump {
    Ladder(int startPos, int endPos) {
        // startPos < endPos , if it's not, simply swap the values
        super(JumpType.LADDER, Math.min(startPos, endPos), Math.max(startPos, endPos));
    }
}
