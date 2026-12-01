package hr.ogcs.hotel.dataassistant;

import io.modelcontextprotocol.spec.McpSchema;
import org.junit.jupiter.api.Test;
import org.springframework.ai.util.JsonHelper;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class ServerDurationTest {

    @Test
    void readsDurationFromContentBlocksAsSerializedByTheMcpClient() {
        List<McpSchema.Content> content = List.of(McpSchema.TextContent.builder("{\"guests\":[]}")
                .meta(Map.of("durationMs", 14L))
                .build());

        // same serialization SyncMcpToolCallback applies to the MCP result's content
        String toolOutput = new JsonHelper().toJson(content);

        assertThat(ServerDuration.of(toolOutput)).isEqualTo(14L);
    }

    @Test
    void returnsNullWithoutReportedDuration() {
        assertThat(ServerDuration.of("[{\"type\":\"text\",\"text\":\"{}\"}]")).isNull();
        assertThat(ServerDuration.of("not json")).isNull();
    }
}
