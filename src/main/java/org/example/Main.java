package org.example;

import io.modelcontextprotocol.json.McpJsonMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        StdioServerTransportProvider transportProvider =
                new StdioServerTransportProvider((McpJsonMapper) new ObjectMapper());

        var syncToolSpecification = McpServerFeatures.SyncToolSpecification.builder()
                .tool(McpSchema.Tool.builder()
                        .name("calculator")
                        .description("Basic calculator")
                        .inputSchema()
                        .build())
                .callHandler((exchange, request) -> {
                    int a = (int) request.arguments().get("a");
                    int b = (int) request.arguments().get("b");
                    int result = a + b;
                    return McpSchema.CallToolResult.builder()
                            .content(List.of(new McpSchema.TextContent("Result: " + result)))
                            .build();
                })
                .build();

        McpSyncServer syncServer = McpServer.sync(transportProvider)
                .serverInfo("my-server", "1.0.0")
                .capabilities(McpSchema.ServerCapabilities.builder()
                        .tools(true)             // Enable tool support with list changes
                        .logging()               // Enable logging support
                        .build())
                .build();

        syncServer.addTool(syncToolSpecification);


        Thread.currentThread().join();
    }
}
