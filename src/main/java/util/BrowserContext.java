package util;

public class BrowserContext {

    private static final ThreadLocal<String> browser = new ThreadLocal<>();

    public static void set(String browserName) {
        browser.set(browserName);
    }

    public static String get() {
        String value = browser.get();
        return value != null ? value : ConfigManager.get("browser", "Chrome");
    }

    public static void clear() {
        browser.remove();
    }

    private BrowserContext() {}
}
