package hr.ogcs.hotel.dataassistant;

import org.jspecify.annotations.Nullable;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/**
 * Extracts the server side processing time of an MCP tool call from its raw result. The
 * sb-hotel MCP server reports it as {@code _meta.durationMs} on every returned content
 * block, e.g. {@code [{"type":"text","text":"...","_meta":{"durationMs":12}}]}.
 */
final class ServerDuration {

    private static final JsonMapper JSON = JsonMapper.shared();

    private ServerDuration() {
    }

    static @Nullable Long of(String toolOutput) {
        try {
            for (JsonNode block : JSON.readTree(toolOutput)) {
                JsonNode duration = block.path("_meta").path("durationMs");
                if (duration.isNumber()) {
                    return duration.longValue();
                }
            }
        } catch (JacksonException e) {
            // not a list of content blocks - no duration reported
        }
        return null;
    }
}
