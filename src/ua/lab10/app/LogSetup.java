package ua.lab10.app;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.ConsoleHandler;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class LogSetup {

    private static final String LOG_FILE = "logs/lab10.log";
    private static final Logger APP = Logger.getLogger("ua.lab10");

    private static Handler console;
    private static Handler file;

    private LogSetup() {
    }

    public static void configure() {
        APP.setUseParentHandlers(false);
        APP.setLevel(Level.FINE);

        console = new ConsoleHandler();
        console.setLevel(Level.WARNING);
        console.setFormatter(new LogFormatter(false));
        APP.addHandler(console);

        try {
            Files.createDirectories(logFile().getParent());
            FileHandler handler = new FileHandler(LOG_FILE, true);
            handler.setEncoding(StandardCharsets.UTF_8.name());
            handler.setLevel(Level.ALL);
            handler.setFormatter(new LogFormatter(true));
            APP.addHandler(handler);
            file = handler;
        } catch (IOException | SecurityException e) {
            APP.log(Level.WARNING,
                    "Log file " + LOG_FILE + " is not available", e);
        }

        APP.config(() -> "Logger level " + APP.getLevel()
                + ", console handler " + console.getLevel()
                + ", file handler " + fileLevel());
    }

    public static void close() {
        for (Handler handler : APP.getHandlers()) {
            handler.close();
        }
    }

    public static Path logFile() {
        return Path.of(LOG_FILE).toAbsolutePath();
    }

    public static String loggerLevel() {
        return String.valueOf(APP.getLevel());
    }

    public static String consoleLevel() {
        return console == null ? "-" : console.getLevel().getName();
    }

    public static String fileLevel() {
        return file == null ? "-" : file.getLevel().getName();
    }

    public static boolean reachesConsole(Level level) {
        return reaches(console, level);
    }

    public static boolean reachesFile(Level level) {
        return reaches(file, level);
    }

    private static boolean reaches(Handler handler, Level level) {
        return handler != null
                && APP.isLoggable(level)
                && level.intValue() >= handler.getLevel().intValue();
    }
}
