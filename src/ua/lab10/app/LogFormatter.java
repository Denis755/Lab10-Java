package ua.lab10.app;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

final class LogFormatter extends Formatter {

    private static final DateTimeFormatter TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final boolean detailed;

    LogFormatter(boolean detailed) {
        this.detailed = detailed;
    }

    @Override
    public String format(LogRecord record) {
        StringBuilder sb = new StringBuilder();
        if (detailed) {
            String time = TIME.format(
                    record.getInstant().atZone(ZoneId.systemDefault()));
            sb.append(time)
                    .append(' ')
                    .append(String.format("%-7s", record.getLevel().getName()))
                    .append(' ')
                    .append(source(record))
                    .append(" - ");
        } else {
            sb.append('[').append(record.getLevel().getName()).append("] ");
        }
        sb.append(formatMessage(record)).append(System.lineSeparator());
        Throwable thrown = record.getThrown();
        if (thrown != null) {
            if (detailed) {
                StringWriter trace = new StringWriter();
                thrown.printStackTrace(new PrintWriter(trace));
                sb.append(trace);
            } else {
                sb.append("    ").append(thrown).append(System.lineSeparator());
            }
        }
        return sb.toString();
    }

    private static String source(LogRecord record) {
        String className = record.getSourceClassName();
        if (className == null) {
            return record.getLoggerName();
        }
        String simple = className.substring(className.lastIndexOf('.') + 1);
        String method = record.getSourceMethodName();
        return method == null ? simple : simple + "." + method;
    }
}
