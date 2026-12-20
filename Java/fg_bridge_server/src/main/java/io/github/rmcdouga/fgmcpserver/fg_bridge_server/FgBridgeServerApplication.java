package io.github.rmcdouga.fgmcpserver.fg_bridge_server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgBridge;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters.FgBridgeInController;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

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
}
