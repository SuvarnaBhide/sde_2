package com.lld;

public class WarnLogProcessor extends LogProcessor {

    public WarnLogProcessor(int level) {
        this.level = level;
    }

    @Override
    protected void write(String message) {
       System.out.println("WARN: " + message);
    }
}
