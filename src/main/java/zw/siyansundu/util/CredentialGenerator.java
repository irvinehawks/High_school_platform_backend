package zw.siyansundu.util;

import org.springframework.stereotype.Component;
import java.security.SecureRandom;
import java.text.Normalizer;
import java.util.Locale;

@Component
public class CredentialGenerator {

    private static final String PASSWORD_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnopqrstuvwxyz23456789!@#$%^&*";
    private static final SecureRandom RANDOM = new SecureRandom();

    public String generateUsername(String firstName, String lastName, String hint, java.util.function.Predicate<String> isAvailable) {
        String base = buildBaseUsername(firstName, lastName, hint);
        String candidate = base;
        int suffix = 0;
        while (!isAvailable.test(candidate)) {
            suffix++;
            candidate = base + suffix;
        }
        return candidate;
    }

    private String buildBaseUsername(String firstName, String lastName, String hint) {
        String f = sanitize(firstName);
        String l = sanitize(lastName);
        String h = sanitize(hint);
        if (!h.isEmpty()) {
            return h.toLowerCase(Locale.ROOT);
        }
        String fi = f.isEmpty() ? "user" : f.substring(0, 1);
        String ln = l.isEmpty() ? "account" : l;
        return (fi + ln).toLowerCase(Locale.ROOT);
    }

    private String sanitize(String input) {
        if (input == null) return "";
        String normalized = Normalizer.normalize(input, Normalizer.Form.NFD)
            .replaceAll("[^\\p{ASCII}]", "");
        return normalized.replaceAll("[^A-Za-z0-9]", "");
    }

    public String generatePassword(int length) {
        int len = Math.max(10, Math.min(length, 20));
        StringBuilder sb = new StringBuilder(len);
        for (int i = 0; i < len; i++) {
            int idx = RANDOM.nextInt(PASSWORD_CHARS.length());
            sb.append(PASSWORD_CHARS.charAt(idx));
        }
        return sb.toString();
    }
}


