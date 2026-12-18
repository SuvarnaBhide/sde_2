package com.lld;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.concurrent.ThreadLocalRandom;

@AllArgsConstructor
@NoArgsConstructor
@Data
public class Dice {
    int totalCount;
    int min;
    int max;

    public int roll() {
        int sum = 0, diceUsed = 0;
        while(diceUsed++ < totalCount) {
            sum += ThreadLocalRandom.current().nextInt(min, max + 1);
        }
        return sum;
    }
}
