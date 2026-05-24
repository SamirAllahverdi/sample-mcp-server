package org.example;

import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.transport.StdioServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;

import java.util.List;

public class Main {

    public static void main(String[] args) throws InterruptedException {
        var transport = new StdioServerTransportProvider();


        McpSchema.Tool sampleTool = new McpSchema.Tool(
                "sample_tool",
                "Returns the sum of two integers",
                """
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
                        """
        );

        McpSyncServer server = McpServer.sync(transport)
                .serverInfo("sample-mcp-server", "1.0.0")
                .tool(sampleTool,
                        (exchange, request) -> {
//                            var args = request.arguments();
//                            int a = ((Number) args.get("a")).intValue();
//                            int b = ((Number) args.get("b")).intValue();
                            System.out.println("Received request for sample_tool with arguments: " + request);
                            int a = 1;
                            int b = 2;
                            return new McpSchema.CallToolResult(
                                    List.of(new McpSchema.TextContent(String.valueOf(a + b))),
                                    false
                            );
                        }
                )
                .build();
        Thread.currentThread().join();
    }
}
