package ua.wyverno.util;

public class CrowdinPathValidator {
    private static final String FORBIDDEN = "\\/:*?\"<>|";

    private CrowdinPathValidator() {}

    /**
     * Перевіряє чи валідний шлях
     * @param path шлях
     * @return повертає чи валідний шлях
     */
    public static boolean isValid(String path) {
        return path != null && !path.isBlank()
                && FORBIDDEN.chars().noneMatch(c -> path.indexOf(c) >= 0);
    }
}
