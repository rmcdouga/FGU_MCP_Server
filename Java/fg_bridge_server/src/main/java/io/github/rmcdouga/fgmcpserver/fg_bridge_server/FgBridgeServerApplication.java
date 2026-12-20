package io.github.rmcdouga.fgmcpserver.fg_bridge_server;

import java.io.IOException;
import java.nio.file.Path;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgBridge;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters.FgBridgeInController;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;
import tools.jackson.databind.json.JsonMapper;

@SpringBootApplication
public class FgBridgeServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FgBridgeServerApplication.class, args);
	}

	@Bean
	FgBridgeIn fgBridgeIn() {
		return new FgBridge();
	}
	
	@Bean
	FgBridgeInController fgBridgeInController(FgBridgeIn fgBridgeIn) {
		return new FgBridgeInController(fgBridgeIn);
	}
	
	@Bean
	ConfigJson configJson(JsonMapper jsonMapper, @Value("${fglistener.config.path:/Users/robmcdougall/SmiteWorks/FG-MCP-Server}")Path configJsonPath) throws IOException {
		ConfigJson.ConfigJsonFactory factory = new ConfigJson.ConfigJsonFactory(jsonMapper);
		return factory.fromPath(configJsonPath);
	}
}
