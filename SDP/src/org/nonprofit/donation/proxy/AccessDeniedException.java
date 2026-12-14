package org.nonprofit.donation.proxy;

/**
 * PROXY pattern (helper): thrown by the {@link DonationServiceProxy} when the
 * signed-in user's role may not do a sensitive operation. The real service is
 * not called.
 *
 * It is an {@link IllegalStateException}, like the "Access denied" of
 * {@link org.nonprofit.core.security.Session#require}, so the console and GUI
 * screens show it through the error message they already show for every
 * broken rule, without a crash or a stack trace.
 */
public class AccessDeniedException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public AccessDeniedException(String message) {
        super("Access denied: " + message);
    }
}
