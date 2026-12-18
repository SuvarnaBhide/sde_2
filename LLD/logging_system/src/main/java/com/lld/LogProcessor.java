package com.lld;

import lombok.Setter;

public abstract class LogProcessor {

    public static int TRACE = 1;
    public static int DEBUG = 2;
    public static int INFO = 3;
    public static int WARN = 4;
    public static int ERROR = 5;
    public static int FATAL = 6;

    int level;

    @Setter
    LogProcessor nextLogger;

    public void log(int level, String message) {
        if (this.level == level) {
            write(message);
            return;
        }

        if (this.nextLogger != null) {
            this.nextLogger.log(level, message);
        }
    }

    abstract protected void write(String message);

}