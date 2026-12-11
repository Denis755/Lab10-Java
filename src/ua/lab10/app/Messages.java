package ua.lab10.app;

import java.text.MessageFormat;
import java.util.List;
import java.util.Locale;
import java.util.MissingResourceException;
import java.util.ResourceBundle;
import java.util.logging.Logger;

public final class Messages {

    public static final List<Locale> SUPPORTED =
            List.of(Locale.ENGLISH, Locale.of("uk"), Locale.GERMAN);

    private static final String BASE_NAME = "location.messages";
    private static final ResourceBundle.Control CONTROL =
            ResourceBundle.Control.getNoFallbackControl(
                    ResourceBundle.Control.FORMAT_PROPERTIES);
    private static final Logger LOG =
            Logger.getLogger(Messages.class.getName());

    private Locale locale;
    private ResourceBundle bundle;

    public Messages(Locale locale) {
        use(locale);
    }

    public void use(Locale locale) {
        bundle = load(locale);
        this.locale = locale;
    }

    public Locale locale() {
        return locale;
    }

    public String get(String key, Object... args) {
        String pattern;
        try {
            pattern = bundle.getString(key);
        } catch (MissingResourceException e) {
            LOG.warning(() -> "No text for key '" + key + "' in language "
                    + locale.getLanguage());
            return key;
        }
        Object[] values = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            values[i] = String.valueOf(args[i]);
        }
        return new MessageFormat(pattern, locale).format(values);
    }

    public static String nativeName(Locale locale) {
        return load(locale).getString("language.name");
    }

    public static Locale find(String language) {
        String code = language.trim();
        if (code.equalsIgnoreCase("ua")) {
            code = "uk";
        }
        for (Locale supported : SUPPORTED) {
            if (supported.getLanguage().equalsIgnoreCase(code)) {
                return supported;
            }
        }
        return null;
    }

    public static Locale defaultLocale() {
        Locale found = find(Locale.getDefault().getLanguage());
        return found == null ? Locale.ENGLISH : found;
    }

    private static ResourceBundle load(Locale locale) {
        return ResourceBundle.getBundle(BASE_NAME, locale, CONTROL);
    }
}
