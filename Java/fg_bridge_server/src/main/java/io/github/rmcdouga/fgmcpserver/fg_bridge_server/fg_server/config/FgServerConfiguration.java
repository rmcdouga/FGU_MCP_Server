package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgBridge;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgExtensionState;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgServerState;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters.FgBridgeInController;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

@Configuration
public class FgServerConfiguration {

	@Bean
	FgBridgeIn fgBridgeIn() {
		return new FgBridge();
	}
	
	@Bean
	FgBridgeInController fgBridgeInController(FgBridgeIn fgBridgeIn) {
		return new FgBridgeInController(fgBridgeIn);
	}
	
	@Bean
	FgExtensionState.FgExtensionStateFactory fgExtensionStateFactory() {
		return FgExtensionState::new;
	}
	
	@Bean
	FgServerState fgServerState(FgExtensionState.FgExtensionStateFactory extensionStateFactory) {
		return new FgServerState(extensionStateFactory);
	}
}
