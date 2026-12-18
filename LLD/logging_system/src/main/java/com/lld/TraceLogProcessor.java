package com.lld;

public class TraceLogProcessor extends LogProcessor {

    public TraceLogProcessor(int level) {
        this.level = level;
    }

    @Override
    protected void write(String message) {
       System.out.println("TRACE: " + message);
    }
}
