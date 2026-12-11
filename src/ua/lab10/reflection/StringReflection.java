package ua.lab10.reflection;

import java.lang.reflect.InaccessibleObjectException;
import java.nio.charset.Charset;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class StringReflection {

    private static final String DEFAULT_REPLACEMENT = "Changed by reflection";
    private static final boolean INPUT_REDIRECTED =
            System.console() == null || !System.console().isTerminal();

    private final Scanner in;
    private final StringMutator mutator;

    StringReflection(Scanner in, StringMutator mutator) {
        this.in = in;
        this.mutator = mutator;
    }

    public static void main(String[] args) {
        StringMutator mutator;
        try {
            mutator = new StringMutator();
        } catch (InaccessibleObjectException e) {
            say("No access to the private fields of String: " + e.getMessage());
            say("Run the program with the JVM option:");
            say("  --add-opens java.base/java.lang=ALL-UNNAMED");
            return;
        } catch (NoSuchFieldException e) {
            say("String has no field " + e.getMessage());
            return;
        }
        Scanner in = new Scanner(System.in, inputCharset());
        new StringReflection(in, mutator).run();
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
        say("Java " + Runtime.version());
        say("Field: " + mutator.fieldInfo());
        say("");
        changeLiteral();
        say("");
        changeTypedString();
    }

    private void changeLiteral() {
        title("1. String created as a literal");
        String literal = "Hello, World!";
        String sameLiteral = "Hello, World!";
        String copy = new String(literal);
        say("String literal = \"Hello, World!\";");
        say("String sameLiteral = \"Hello, World!\";");
        say("String copy = new String(literal);");
        say("literal == sameLiteral: " + (literal == sameLiteral));
        say("");
        show("Before", literal);
        String replacement = readReplacement();
        if (replacement == null || !change(literal, replacement)) {
            return;
        }
        show("After", literal);
        say("");
        say("sameLiteral (the same object from the string pool): "
                + sameLiteral);
        say("copy (a separate String object):                   " + copy);
        System.out.printf("Literal \"Hello, World!\" used in the code again:"
                + "      %s%n",
                "Hello, World!");
    }

    private void changeTypedString() {
        title("2. String typed from the keyboard");
        String typed = readLine("Enter a string: ");
        if (typed == null) {
            return;
        }
        say("");
        show("Before", typed);
        String replacement = readReplacement();
        if (replacement == null || !change(typed, replacement)) {
            return;
        }
        show("After", typed);
    }

    private String readReplacement() {
        String line = readLine("New value (Enter = \""
                + DEFAULT_REPLACEMENT + "\"): ");
        if (line == null) {
            return null;
        }
        if (line.isEmpty()) {
            say("Using the value set in the program.");
            return DEFAULT_REPLACEMENT;
        }
        return line;
    }

    private boolean change(String target, String replacement) {
        try {
            mutator.change(target, replacement);
            say("value field replaced through reflection.");
            return true;
        } catch (IllegalAccessException | RuntimeException e) {
            say("Could not change the string: " + e);
            return false;
        }
    }

    private void show(String label, String s) {
        say(label + ": \"" + s + "\" (length " + s.length()
                + ", hashCode " + s.hashCode() + ")");
        try {
            say(mutator.describe(s));
        } catch (IllegalAccessException e) {
            say("  value is not readable: " + e.getMessage());
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        try {
            String line = in.nextLine().replace("﻿", "");
            if (INPUT_REDIRECTED) {
                say(line);
            }
            return line;
        } catch (NoSuchElementException e) {
            say("");
            return null;
        }
    }

    private static void title(String text) {
        say("========== " + text + " ==========");
    }

    private static void say(String text) {
        System.out.println(text);
    }
}
