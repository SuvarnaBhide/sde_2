package com.lld;

import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@Data
public class Jump {
    int startPos;
    int endPos;
    JumpType type;

    enum JumpType {
        SNAKE, LADDER;
    }

    Jump(JumpType type, int startPos, int endPos) {
        this.type = type;

        if (startPos == endPos) endPos++;
        this.startPos = startPos;
        this.endPos = endPos;
    }
}
