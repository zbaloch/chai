package com.chaihq.webapp.utilities;

import java.util.Calendar;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Server-side checks for the sign-up and magic-link forms. Bots post straight to these endpoints, so the
 * browser's own checks count for nothing: names must look like names (no digits, links or gibberish), emails
 * must be plain addresses, and a login link goes to the same address at most once every few minutes.
 */
public final class SignupRules {

    /** How long a login link works. */
    public static final int LINK_TTL_MINUTES = 60;
    /** At most one login link per address in this many minutes. */
    public static final int RESEND_MINUTES = 10;

    public static final int NAME_MAX = 40;
    private static final int NAME_MAX_WORDS = 4;
    private static final int EMAIL_MAX = 254;
    private static final int ORGANIZATION_MAX = 100;

    // Letters (any script) and accents, joined by spaces, hyphens, apostrophes or periods; starts with a letter
    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L}\\p{M} '’.\\-]*$");
    // A period straight before a letter reads as a domain ("site.com"), not an initial ("J. Smith")
    private static final Pattern DOT_BEFORE_LETTER = Pattern.compile("\\.\\p{L}");
    // Six consonants in a row is keyboard mashing ("rtklqgizoe"), not a name
    private static final Pattern CONSONANT_RUN = Pattern.compile("[bcdfghjklmnpqrstvwxz]{6,}");

    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9_%+\\-]+(\\.[A-Za-z0-9_%+\\-]+)*@[A-Za-z0-9](?:[A-Za-z0-9\\-]*[A-Za-z0-9])?(?:\\.[A-Za-z0-9](?:[A-Za-z0-9\\-]*[A-Za-z0-9])?)*\\.[A-Za-z]{2,}$");

    private static final Pattern LINK_LIKE = Pattern.compile(
            "(?i)(://|www\\.|[\\p{L}\\p{N}\\-]\\.(com|net|org|io|co|xyz|ru|cn|top|info|biz|link|app|dev|site|online|me|ly|gl)\\b)");
    private static final Pattern ORGANIZATION_FORBIDDEN = Pattern.compile("[<>{}\\[\\]\"\\\\|^`@=]");

    private SignupRules() {
    }

    /** Trims and collapses runs of whitespace (including newlines) to one space; null stays null. */
    public static String tidy(String value) {
        return value == null ? null : value.trim().replaceAll("\\s+", " ");
    }

    public static boolean isValidName(String name) {
        if (name == null || name.isEmpty() || name.length() > NAME_MAX) {
            return false;
        }
        if (!NAME.matcher(name).matches() || DOT_BEFORE_LETTER.matcher(name).find()) {
            return false;
        }
        if (name.split(" ").length > NAME_MAX_WORDS) {
            return false;
        }
        return !CONSONANT_RUN.matcher(name.toLowerCase(Locale.ROOT)).find();
    }

    public static boolean isValidEmail(String email) {
        if (email == null || email.length() > EMAIL_MAX || !EMAIL.matcher(email).matches()) {
            return false;
        }
        // Gmail ignores dots, so bots send to "a.b.c.d@gmail.com" variants to mail one inbox over and over
        String lower = email.toLowerCase(Locale.ROOT);
        int at = lower.indexOf('@');
        String domain = lower.substring(at + 1);
        if (domain.equals("gmail.com") || domain.equals("googlemail.com")) {
            long dots = lower.substring(0, at).chars().filter(c -> c == '.').count();
            return dots <= 2;
        }
        return true;
    }

    public static boolean isValidOrganizationName(String name) {
        return name != null && name.length() >= 2 && name.length() <= ORGANIZATION_MAX
                && !ORGANIZATION_FORBIDDEN.matcher(name).find() && !LINK_LIKE.matcher(name).find();
    }

    /** True when a login link with this expiry was sent less than {@link #RESEND_MINUTES} ago. */
    public static boolean sentRecently(Calendar tokenExpirationDate) {
        if (tokenExpirationDate == null) {
            return false;
        }
        long sentAt = tokenExpirationDate.getTimeInMillis() - LINK_TTL_MINUTES * 60_000L;
        return System.currentTimeMillis() < sentAt + RESEND_MINUTES * 60_000L;
    }
}
