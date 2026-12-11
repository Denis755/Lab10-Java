package ua.lab10.reflection;

import java.lang.reflect.Field;

public final class StringMutator {

    private static final int PREVIEW = 12;

    private final Field value;
    private final Field coder;
    private final Field hash;
    private final Field hashIsZero;

    public StringMutator() throws NoSuchFieldException {
        value = open("value");
        coder = openIfPresent("coder");
        hash = openIfPresent("hash");
        hashIsZero = openIfPresent("hashIsZero");
    }

    private static Field open(String name) throws NoSuchFieldException {
        Field field = String.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    private static Field openIfPresent(String name) {
        try {
            return open(name);
        } catch (NoSuchFieldException e) {
            return null;
        }
    }

    public String fieldInfo() {
        return value.toString();
    }

    public void change(String target, String replacement)
            throws IllegalAccessException {
        if (value.getType() == char[].class) {
            value.set(target, replacement.toCharArray());
        } else {
            byte[] bytes = (byte[]) value.get(replacement);
            value.set(target, bytes.clone());
            if (coder != null) {
                coder.setByte(target, coder.getByte(replacement));
            }
        }
        if (hash != null) {
            hash.setInt(target, 0);
        }
        if (hashIsZero != null) {
            hashIsZero.setBoolean(target, false);
        }
    }

    public String describe(String s) throws IllegalAccessException {
        Object raw = value.get(s);
        StringBuilder sb = new StringBuilder("  value = ");
        String details = "";
        if (raw instanceof char[] chars) {
            sb.append("char[").append(chars.length).append("] {");
            for (int i = 0; i < Math.min(chars.length, PREVIEW); i++) {
                sb.append(i == 0 ? "" : ", ")
                        .append('\'').append(chars[i]).append('\'');
            }
            sb.append(chars.length > PREVIEW ? ", ...}" : "}");
        } else if (raw instanceof byte[] bytes) {
            sb.append("byte[").append(bytes.length).append("] {");
            for (int i = 0; i < Math.min(bytes.length, PREVIEW); i++) {
                sb.append(i == 0 ? "" : ", ").append(bytes[i]);
            }
            sb.append(bytes.length > PREVIEW ? ", ...}" : "}");
            if (coder != null) {
                byte c = coder.getByte(s);
                details = "coder = " + c + (c == 0 ? " (LATIN1)" : " (UTF16)")
                        + ", ";
            }
        }
        sb.append(System.lineSeparator()).append("  ").append(details)
                .append("array @")
                .append(Integer.toHexString(System.identityHashCode(raw)));
        return sb.toString();
    }
}
