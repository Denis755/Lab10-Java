package ua.lab10.app;

import ua.lab10.tree.RedBlackTree;

import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.Random;
import java.util.Scanner;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOG = Logger.getLogger(Main.class.getName());
    private static final int DEFAULT_COUNT = 15;
    private static final int MAX_COUNT = 500;
    private static final int MAX_DRAW_WIDTH = 150;
    private static final int MENU_ITEMS = 13;
    private static final Level[] LEVELS = {
            Level.SEVERE, Level.WARNING, Level.INFO, Level.CONFIG,
            Level.FINE, Level.FINER, Level.FINEST
    };
    private static final boolean INPUT_REDIRECTED =
            System.console() == null || !System.console().isTerminal();

    private final RedBlackTree<Integer> tree = new RedBlackTree<>();
    private final Random random = new Random();
    private final Scanner in;
    private final Messages msg;

    Main(Scanner in, Messages msg) {
        this.in = in;
        this.msg = msg;
    }

    public static void main(String[] args) {
        LogSetup.configure();
        LOG.info("Program started");
        try {
            Messages msg = new Messages(startLocale(args));
            LOG.info(() -> "Interface language: " + msg.locale().getLanguage());
            new Main(new Scanner(System.in, inputCharset()), msg).run();
        } catch (MissingResourceException e) {
            LOG.log(Level.SEVERE, "Language files not found, add the resources "
                    + "folder to the class path: -cp \"out;resources\"", e);
        } finally {
            LOG.info("Program finished");
            LogSetup.close();
        }
    }

    private static Locale startLocale(String[] args) {
        Locale locale = Messages.defaultLocale();
        if (args.length > 0) {
            Locale chosen = Messages.find(args[0]);
            if (chosen == null) {
                LOG.warning(() -> "Unsupported language '" + args[0]
                        + "', using " + Messages.defaultLocale().getLanguage());
            } else {
                locale = chosen;
            }
        }
        return locale;
    }

    private static Charset inputCharset() {
        try {
            return Charset.forName(System.getProperty("stdin.encoding",
                    Charset.defaultCharset().name()));
        } catch (RuntimeException e) {
            return Charset.defaultCharset();
        }
    }

    private void run() {
        say(msg.get("legend"));
        while (true) {
            printMenu();
            String choice = readLine(msg.get("menu.choose"));
            if (choice == null || choice.equals("0")) {
                say(msg.get("bye"));
                return;
            }
            LOG.fine(() -> "Menu option " + choice);
            say("");
            try {
                switch (choice) {
                    case "1" -> fillRandom(false);
                    case "2" -> fillRandom(true);
                    case "3" -> enterFromKeyboard();
                    case "4" -> addOne();
                    case "5" -> removeOne();
                    case "6" -> findOne();
                    case "7" -> printTraversals();
                    case "8" -> showTree();
                    case "9" -> showSideways();
                    case "10" -> printInfo();
                    case "11" -> clearTree();
                    case "12" -> chooseLanguage();
                    case "13" -> checkLogging();
                    default -> {
                        LOG.warning(() -> "Unknown menu option '"
                                + choice + "'");
                        say(msg.get("menu.unknown", choice));
                    }
                }
            } catch (RuntimeException e) {
                LOG.log(Level.SEVERE, "Menu option " + choice + " failed", e);
                say(msg.get("error.unexpected", e.getMessage()));
            }
            say("");
        }
    }

    private void printMenu() {
        title(msg.get("menu.title", tree.size()));
        for (int i = 1; i <= MENU_ITEMS; i++) {
            say(String.format("%2d - %s", i, msg.get("menu." + i)));
        }
        say(String.format("%2d - %s", 0, msg.get("menu.0")));
    }

    private void fillRandom(boolean sorted) {
        String prompt = msg.get("fill.count", 1, MAX_COUNT, DEFAULT_COUNT);
        Integer count = readInt(prompt, DEFAULT_COUNT, 1, MAX_COUNT);
        if (count == null) {
            return;
        }
        fill(randomDistinct(count), sorted);
    }

    private void fill(List<Integer> numbers, boolean sorted) {
        say(msg.get("fill.random", numbers));
        if (sorted) {
            Collections.sort(numbers);
            say(msg.get("fill.sorted", numbers));
        }
        tree.clear();
        for (int number : numbers) {
            tree.add(number);
        }
        LOG.info(() -> "New tree from " + numbers.size() + " random numbers"
                + (sorted ? " sorted ascending" : "")
                + ", height " + tree.height());
        say(msg.get("fill.inserted", numbers.size()));
        say("");
        showTree();
        say("");
        printHeights(numbers);
    }

    private void enterFromKeyboard() {
        String line = readLine(msg.get("keyboard.prompt"));
        if (line == null) {
            return;
        }
        List<Integer> numbers = parseNumbers(line);
        if (numbers.isEmpty()) {
            LOG.warning("No numbers in the typed line");
            say(msg.get("keyboard.none"));
            return;
        }
        List<Integer> added = new ArrayList<>();
        List<Integer> duplicates = new ArrayList<>();
        for (int number : numbers) {
            (tree.add(number) ? added : duplicates).add(number);
        }
        LOG.info(() -> "Added " + added.size() + " of " + numbers.size()
                + " typed numbers, duplicates: " + duplicates);
        say(msg.get("keyboard.order", numbers));
        say(duplicates.isEmpty()
                ? msg.get("keyboard.added", added.size())
                : msg.get("keyboard.skipped", added.size(), duplicates));
        say("");
        showTree();
        say("");
        printHeights(numbers);
    }

    private void addOne() {
        Integer number = readAnyInt(msg.get("add.prompt"));
        if (number == null) {
            return;
        }
        boolean added = tree.add(number);
        LOG.fine(() -> "add(" + number + ") = " + added);
        say(added ? msg.get("add.done", number)
                : msg.get("add.exists", number));
        say("");
        showTree();
    }

    private void removeOne() {
        if (tree.isEmpty()) {
            LOG.warning("Remove requested on an empty tree");
            say(msg.get("remove.empty"));
            return;
        }
        say(msg.get("remove.keys", tree));
        Integer number = readAnyInt(msg.get("remove.prompt"));
        if (number == null) {
            return;
        }
        boolean removed = tree.remove(number);
        LOG.fine(() -> "remove(" + number + ") = " + removed);
        say(removed ? msg.get("remove.done", number)
                : msg.get("remove.missing", number));
        say("");
        showTree();
    }

    private void findOne() {
        Integer number = readAnyInt(msg.get("find.prompt"));
        if (number == null) {
            return;
        }
        List<Integer> path = tree.searchPath(number);
        boolean found = tree.contains(number);
        LOG.fine(() -> "contains(" + number + ") = " + found
                + " after " + path.size() + " comparisons");
        say(found ? msg.get("find.found", number)
                : msg.get("find.missing", number));
        String shown = path.isEmpty() ? msg.get("tree.empty") : joinPath(path);
        say(msg.get("find.path", shown, path.size()));
    }

    private void clearTree() {
        int size = tree.size();
        tree.clear();
        LOG.info(() -> "Tree cleared, " + size + " nodes removed");
        say(msg.get("tree.cleared"));
    }

    private void showTree() {
        if (tree.isEmpty()) {
            say(msg.get("tree.empty"));
            return;
        }
        String picture = tree.draw();
        if (maxLineLength(picture) > MAX_DRAW_WIDTH) {
            LOG.fine("Tree is too wide, drawing it sideways");
            say(msg.get("tree.tooWide"));
            picture = tree.drawSideways();
        }
        say(picture);
    }

    private void showSideways() {
        say(tree.isEmpty() ? msg.get("tree.empty") : tree.drawSideways());
    }

    private void printTraversals() {
        say(msg.get("trav.in", tree.inOrder()));
        say(msg.get("trav.pre", tree.preOrder()));
        say(msg.get("trav.post", tree.postOrder()));
        say(msg.get("trav.level", tree.levelOrder()));
    }

    private void printInfo() {
        say(msg.get("info.size", tree.size()));
        if (!tree.isEmpty()) {
            say(msg.get("info.minmax", tree.min(), tree.max()));
        }
        say(msg.get("info.height", tree.height(), heightLimit(tree.size())));
        say(msg.get("info.black", tree.blackHeight()));
        try {
            tree.checkInvariants();
            LOG.fine(() -> "Rule check passed for " + tree.size() + " nodes");
            say(msg.get("info.ok"));
        } catch (IllegalStateException e) {
            LOG.log(Level.SEVERE, "Red-black tree rules are broken", e);
            say(msg.get("info.broken", e.getMessage()));
        }
    }

    private void printHeights(List<Integer> insertionOrder) {
        say(msg.get("heights.rbt", tree.height(), heightLimit(tree.size())));
        say(msg.get("heights.bst", plainBstHeight(insertionOrder)));
        say(msg.get("heights.black", tree.blackHeight()));
    }

    private void chooseLanguage() {
        say(msg.get("lang.title"));
        List<Locale> locales = Messages.SUPPORTED;
        int current = locales.indexOf(msg.locale()) + 1;
        for (int i = 0; i < locales.size(); i++) {
            String mark = i + 1 == current ? "  *" : "";
            say(String.format("%2d - %s%s", i + 1,
                    Messages.nativeName(locales.get(i)), mark));
        }
        Integer number = readInt(msg.get("lang.prompt", current),
                current, 1, locales.size());
        if (number == null) {
            return;
        }
        Locale old = msg.locale();
        msg.use(locales.get(number - 1));
        LOG.info(() -> "Language changed: " + old.getLanguage()
                + " -> " + msg.locale().getLanguage());
        say(msg.get("lang.changed", Messages.nativeName(msg.locale())));
    }

    private void checkLogging() {
        title(msg.get("log.title"));
        say(msg.get("log.logger", LogSetup.loggerLevel()));
        say(msg.get("log.console", LogSetup.consoleLevel()));
        say(msg.get("log.file", LogSetup.fileLevel(), LogSetup.logFile()));
        say(msg.get("log.note"));
        say("");
        String format = "  %-8s %-9s %s";
        say(String.format(format, msg.get("log.col.level"),
                msg.get("log.col.console"), msg.get("log.col.file")));
        for (Level level : LEVELS) {
            say(String.format(format, level.getName(),
                    yesNo(LogSetup.reachesConsole(level)),
                    yesNo(LogSetup.reachesFile(level))));
        }
        say("");
        say(msg.get("log.sending"));
        for (Level level : LEVELS) {
            LOG.log(level, "Test message with level {0}", level.getName());
        }
    }

    private String yesNo(boolean value) {
        return value ? msg.get("yes") : msg.get("no");
    }

    private String heightLimit(int n) {
        double limit = 2 * Math.log(n + 1) / Math.log(2);
        return String.format(msg.locale(), "%.1f", limit);
    }

    private static String joinPath(List<Integer> path) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < path.size(); i++) {
            sb.append(i == 0 ? "" : " -> ").append(path.get(i));
        }
        return sb.toString();
    }

    private static int maxLineLength(String text) {
        int max = 0;
        for (String line : text.split("\n")) {
            max = Math.max(max, line.length());
        }
        return max;
    }

    private List<Integer> randomDistinct(int count) {
        int bound = Math.max(99, count * 3);
        Set<Integer> numbers = new LinkedHashSet<>();
        while (numbers.size() < count) {
            numbers.add(1 + random.nextInt(bound));
        }
        return new ArrayList<>(numbers);
    }

    static int plainBstHeight(List<Integer> order) {
        int n = order.size();
        int[] keys = new int[n];
        int[] left = new int[n];
        int[] right = new int[n];
        int count = 0;
        int height = 0;
        for (int value : order) {
            if (count == 0) {
                keys[count] = value;
                left[count] = -1;
                right[count] = -1;
                count++;
                height = 1;
                continue;
            }
            int cur = 0;
            int depth = 1;
            while (keys[cur] != value) {
                int[] side = value < keys[cur] ? left : right;
                depth++;
                if (side[cur] == -1) {
                    keys[count] = value;
                    left[count] = -1;
                    right[count] = -1;
                    side[cur] = count++;
                    height = Math.max(height, depth);
                    break;
                }
                cur = side[cur];
            }
        }
        return height;
    }

    private List<Integer> parseNumbers(String line) {
        List<Integer> numbers = new ArrayList<>();
        List<String> wrong = new ArrayList<>();
        for (String token : line.trim().split("[\\s,;]+")) {
            if (token.isEmpty()) {
                continue;
            }
            try {
                numbers.add(Integer.parseInt(token));
            } catch (NumberFormatException e) {
                wrong.add(token);
            }
        }
        if (!wrong.isEmpty()) {
            LOG.warning(() -> "Ignored tokens that are not integers: " + wrong);
            say(msg.get("input.ignored", wrong));
        }
        return numbers;
    }

    private String readLine(String prompt) {
        System.out.print(prompt + " ");
        if (!in.hasNextLine()) {
            say("");
            LOG.fine("End of input");
            return null;
        }
        String line = in.nextLine().replace("﻿", "").trim();
        if (INPUT_REDIRECTED) {
            say(line);
        }
        return line;
    }

    private Integer readAnyInt(String prompt) {
        return readInt(prompt, null, Integer.MIN_VALUE, Integer.MAX_VALUE);
    }

    private Integer readInt(String prompt, Integer defaultValue,
                            int min, int max) {
        while (true) {
            String line = readLine(prompt);
            if (line == null) {
                return null;
            }
            if (line.isEmpty() && defaultValue != null) {
                return defaultValue;
            }
            try {
                int value = Integer.parseInt(line);
                if (value >= min && value <= max) {
                    return value;
                }
                LOG.warning(() -> "Number " + value + " is out of range "
                        + min + ".." + max);
                say(msg.get("input.range", min, max));
            } catch (NumberFormatException e) {
                LOG.warning(() -> "Not an integer: '" + line + "'");
                say(msg.get("input.notInteger", line));
            }
        }
    }

    private static void title(String text) {
        say("========== " + text + " ==========");
    }

    private static void say(String text) {
        System.out.println(text);
    }
}
