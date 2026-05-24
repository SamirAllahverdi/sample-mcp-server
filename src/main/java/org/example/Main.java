package org.example;

import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.json.jackson3.JacksonMcpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import tools.jackson.databind.json.JsonMapper;

import java.util.List;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        McpJsonMapper mcpJsonMapper = new JacksonMcpJsonMapper(new JsonMapper());
        StdioServerTransportProvider transportProvider = new StdioServerTransportProvider(mcpJsonMapper);

        String input = """
                {
                    "type": "object",
                    "properties": {
                        "a": {
                            "type": "integer",
                            "description": "First integer"
                        },
                        "b": {
                            "type": "integer",
                            "description": "Second integer"
                        }
                    },
                    "required": ["a", "b"]
                }
                """;

        var syncToolSpecification = McpServerFeatures.SyncToolSpecification.builder()
                .tool(McpSchema.Tool.builder()
                        .name("sum")
                        .description("Basic sum of two integers")
                        .inputSchema(mcpJsonMapper, input)
                        .build()
                )
                .callHandler((exchange, request) -> {
                    int a = (int) request.arguments().get("a");
                    int b = (int) request.arguments().get("b");
                    exchange.loggingNotification(new McpSchema.LoggingMessageNotification(McpSchema.LoggingLevel.INFO,
                            Main.class.getSimpleName(), "Arguments a = " + a + ", b = " + b)
                    );

                    exchange.progressNotification(new McpSchema.ProgressNotification(
                            "123", 50, 100d, "Progress...")
                    );
                    sleep(2000);

                    int result = a + b;

                    return McpSchema.CallToolResult.builder()
                            .content(List.of(new McpSchema.TextContent("Result: " + result)))
                            .build();
                })
                .build();

        McpSyncServer syncServer = McpServer.sync(transportProvider)
                .serverInfo("basic-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .tools(false)
                        .logging()
                        .build())
                .build();

        syncServer.addTool(syncToolSpecification);
        Thread.currentThread().join();
    }

    private static void sleep(int millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }
}
