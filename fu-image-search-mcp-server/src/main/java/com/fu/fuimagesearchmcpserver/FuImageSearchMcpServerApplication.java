package com.fu.fuimagesearchmcpserver;

import com.fu.fuimagesearchmcpserver.tools.ImageSearchTool;
import org.springframework.ai.model.function.FunctionCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
public class FuImageSearchMcpServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FuImageSearchMcpServerApplication.class, args);
	}
	@Bean
	public ToolCallbackProvider imageSearchToolCallbackProvider(ImageSearchTool imageSearchTool) {
		//ToolCallbackProvider.from((List<? extends FunctionCallback>) List.of(imageSearchTool));
		return MethodToolCallbackProvider.builder()
				.toolObjects(imageSearchTool)
				.build();
    }
}
