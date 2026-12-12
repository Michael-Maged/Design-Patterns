package org.nonprofit.communication.adapter.external;

import java.util.Map;

/**
 * ADAPTER pattern (Adaptee): a stand-in for the Facebook Graph API.
 *
 * Third-party code we cannot edit: it posts to a page from a key/value
 * payload ({@code "message"}, optional {@code "tags"}) and answers with a
 * key/value response holding either an {@code "id"} or an {@code "error"}.
 * {@code FacebookAdapter} makes it fit our interface.
 *
 * Nothing is posted for real and nothing is printed.
 */
public class FacebookGraphApi {
    private final String accessToken;
    private int nextPost = 1;

    public FacebookGraphApi(String accessToken) {
        this.accessToken = accessToken;
    }

    /**
     * Publishes a post on a page.
     *
     * @param pageId  the page to post on
     * @param payload {@code "message"} (required) and {@code "tags"} (optional)
     * @return {@code {"id": "<pageId>_<n>"}} or {@code {"error": "<reason>"}}
     */
    public Map<String, String> postToPage(String pageId, Map<String, String> payload) {
        if (accessToken == null || accessToken.isBlank()) {
            return Map.of("error", "Invalid OAuth access token");
        }
        if (pageId == null || pageId.isBlank()) {
            return Map.of("error", "Unknown page");
        }
        String message = payload == null ? null : payload.get("message");
        if (message == null || message.isBlank()) {
            return Map.of("error", "A post needs a message");
        }
        return Map.of("id", pageId + "_" + nextPost++);
    }
}
