package util;

public class OddParser {

    // iddaa.com oranları virgülle (1,85) veya nokta (1.85) formatında gösterebilir
    public static double parse(String oddText) {
        if (oddText == null) return 0.0;
        String cleaned = oddText.trim();
        if (cleaned.isEmpty() || cleaned.equals("--") || cleaned.equals("0.00") || cleaned.equals("0,00")) {
            return 0.0;
        }
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("[0-9]+[.,][0-9]+").matcher(cleaned);
        if (m.find()) return Double.parseDouble(m.group().replace(",", "."));
        return 0.0;
    }

    // Floating-point çarpımı 2 ondalığa yuvarlanır
    public static double multiply(double... odds) {
        double result = 1.0;
        for (double odd : odds) result *= odd;
        return Math.round(result * 100.0) / 100.0;
    }

    public static double parseCurrency(String text) {
        if (text == null) return 0.0;
        String cleaned = text.trim()
                .replaceAll("\\.(\\d{3})", "$1")
                .replace(",", ".");
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("[0-9]+\\.?[0-9]*").matcher(cleaned);
        if (m.find()) return Double.parseDouble(m.group());
        return 0.0;
    }
}
