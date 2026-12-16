package com.chaihq.webapp.utilities;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Calendar;

import org.junit.jupiter.api.Test;

class SignupRulesTest {

    @Test
    void acceptsRealNames() {
        for (String name : new String[] { "Zaheer", "Mary Ann", "O'Brien", "Jean-Luc", "José", "Müller", "Hirschfeld",
                "Nguyễn", "محمد", "王", "J. R.", "Li", "Fitz Hugh", "D’Angelo", "Szczepański" }) {
            assertTrue(SignupRules.isValidName(SignupRules.tidy(name)), name);
        }
    }

    @Test
    void rejectsSpamAndJunkNames() {
        for (String name : new String[] {
                "3000 CODE!! GRAB -- https://www.google.com/share.google?q=F5AS28z4WmRVheeFY",
                "Your account has 00 ready. NEXT >>> https://example.com",
                "rtklqgizoe", "Pqkcpp", "visit site.com", "www.spam", "abc123", "<b>x</b>",
                "a b c d e", "", "   ", null, "x".repeat(41), "-dash" }) {
            assertFalse(SignupRules.isValidName(SignupRules.tidy(name)), String.valueOf(name));
        }
    }

    @Test
    void checksEmails() {
        for (String email : new String[] { "zaheer@example.com", "first.last@gmail.com", "a+tag@sub.example.co.uk",
                "tompersinge.r@gmail.com" }) {
            assertTrue(SignupRules.isValidEmail(email), email);
        }
        for (String email : new String[] { "m.ary.b...fitz.hug.h@gmail.com", "rmb.o.bli.t@gmail.com",
                "em.i.ceq.o.p.am.em03@gmail.com", "no-at-sign", "a@b", "x'y@example.com", "a@-b.com",
                ".a@example.com", "a.@example.com", null }) {
            assertFalse(SignupRules.isValidEmail(email), String.valueOf(email));
        }
    }

    @Test
    void checksOrganizationNames() {
        assertTrue(SignupRules.isValidOrganizationName("Acme Corp"));
        assertTrue(SignupRules.isValidOrganizationName("Smith & Sons Ltd."));
        assertFalse(SignupRules.isValidOrganizationName("Grab code at bit.ly/x"));
        assertFalse(SignupRules.isValidOrganizationName("https://spam"));
        assertFalse(SignupRules.isValidOrganizationName("x"));
    }

    @Test
    void limitsResends() {
        Calendar justSent = Calendar.getInstance();
        justSent.add(Calendar.MINUTE, SignupRules.LINK_TTL_MINUTES - 1);
        assertTrue(SignupRules.sentRecently(justSent));

        Calendar sentLongAgo = Calendar.getInstance();
        sentLongAgo.add(Calendar.MINUTE, SignupRules.LINK_TTL_MINUTES - SignupRules.RESEND_MINUTES - 1);
        assertFalse(SignupRules.sentRecently(sentLongAgo));

        assertFalse(SignupRules.sentRecently(null));
    }
}
