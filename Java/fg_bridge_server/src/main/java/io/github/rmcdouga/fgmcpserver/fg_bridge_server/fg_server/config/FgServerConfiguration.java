package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.ConfigJson;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgBridge;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgExtensionState;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgServerState;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters.FgBridgeInController;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class FgServerConfiguration {

	@Bean
	FgBridgeIn fgBridgeIn(JsonMapper jsonMapper, FgServerState fgServerState) {
		return new FgBridge(jsonMapper, fgServerState);
	}
	
	@Bean
	FgBridgeInController fgBridgeInController(FgBridgeIn fgBridgeIn, JsonMapper jsonMapper) {
		return new FgBridgeInController(fgBridgeIn, jsonMapper);
	}
	
	@Bean
	FgExtensionState.FgExtensionStateFactory fgExtensionStateFactory() {
		return FgExtensionState::new;
	}
	
	@Bean
	FgServerState fgServerState(FgExtensionState.FgExtensionStateFactory extensionStateFactory, ConfigJson configJson) {
		return new FgServerState(extensionStateFactory, configJson);
	}
}
