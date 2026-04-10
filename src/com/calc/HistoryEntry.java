package com.calc;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class HistoryEntry implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String expression;
    private final String result;
    private final LocalDateTime timestamp;

    public HistoryEntry(String expression, String result) {
        this.expression = expression;
        this.result = result;
        this.timestamp = LocalDateTime.now();
    }

    public String getExpression() { return expression; }
    public String getResult()     { return result; }

    public String getDisplayText() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        return timestamp.format(fmt) + "  " + expression + " = " + result;
    }

    @Override
    public String toString() {
        return expression + " = " + result;
    }
}