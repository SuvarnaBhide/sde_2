package com.lld;

import lombok.extern.java.Log;

public class Main {
    static void main() {

        LogProcessor logger = getChainOfLoggers();

        logger.log(LogProcessor.TRACE, "This is a TRACE level message.");
        logger.log(LogProcessor.DEBUG, "This is a DEBUG level message.");
        logger.log(LogProcessor.INFO, "This is a INFO level message.");
        logger.log(LogProcessor.WARN, "This is a WARN level message.");
        logger.log(LogProcessor.ERROR, "This is a ERROR level message.");
        logger.log(LogProcessor.FATAL, "This is a FATAL level message.");
    }

    private static LogProcessor getChainOfLoggers() {
        LogProcessor trace = new TraceLogProcessor(LogProcessor.TRACE);
        LogProcessor debug = new DebugLogProcessor(LogProcessor.DEBUG);
        LogProcessor info = new InfoLogProcessor(LogProcessor.INFO);
        LogProcessor warn = new WarnLogProcessor(LogProcessor.WARN);
        LogProcessor error = new ErrorLogProcessor(LogProcessor.ERROR);
        LogProcessor fatal = new FatalLogProcessor(LogProcessor.FATAL);

        // Dynamic Chaining
        trace.setNextLogger(debug);
        debug.setNextLogger(info);
        info.setNextLogger(warn);
        warn.setNextLogger(error);
        error.setNextLogger(fatal);
        fatal.setNextLogger(null);

        return trace;
    }
}
