package io.github.rmcdouga.fgmcpserver.fg_listener;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.List;
import java.nio.file.Path;
import java.util.Map;
import java.util.concurrent.Executors;

import org.springframework.boot.ApplicationArguments;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jackson.JacksonMixin;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import io.github.rmcdouga.fgmcpserver.fg_listener.JsonData.JsonDataException;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiChatProcessor;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiChatProcessor.ReadTools;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiHarness;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiHarness.PromptBuilder.ReadTool;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ListenerState;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ListenerRuntimeConfig;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.FileListenerStateStore;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.ListenerRuntimeLock;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.SpringRestClientBridgeConnection;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.BridgeServer;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.BridgeStatus;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.SpringAiHarnessConnection;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.AiHarnessConnection;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.BridgeConnection;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;
import org.springaicommunity.acp.harness.client.AcpHarnessClient;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

@SpringBootApplication
public class FgListenerApplication {

	public static void main(String[] args) {
		SpringApplication.run(FgListenerApplication.class, args);
	}

	@Bean
	JsonData.JsonDataFactory jsonData(JsonMapper jsonMapper) {
		var jsonFactory = new JacksonJsonData.JacksonJsonDataFactory(jsonMapper);
		return jsonFactory::parseJson;
	}
	
	@Bean
	ConfigJson configJson(JsonData.JsonDataFactory jsonData, @Value("${fglistener.config.path:/Users/robmcdougall/SmiteWorks/FG-MCP-Server}")Path configJsonPath) throws JsonDataException, IOException {
		ConfigJson.ConfigJsonFactory factory = new ConfigJson.ConfigJsonFactory(jsonData);
		return factory.fromPath(configJsonPath);
	}
	
	@Bean
	BridgeConnection bridgeConnection(RestClient.Builder restClientBuilder, ConfigJson configJson) {
		return new SpringRestClientBridgeConnection(restClientBuilder, "http://127.0.0.1:" + configJson.port(), configJson.token());
	}
	
	@Bean
	AiChatProcessor aiChatProcessor(BridgeServer bridgeConnection, AiHarness aiModel, ListenerState listenerState,
			ListenerStateStore listenerStateStore, ListenerRuntimeConfig runtimeConfig, ReadTools readTools) {
		return new AiChatProcessor(bridgeConnection, Executors.newVirtualThreadPerTaskExecutor(), aiModel, listenerState,
				listenerStateStore, runtimeConfig.campaignLock(), readTools);
	}

	@Bean
	BridgeServer bridgeServer(JsonMapper jsonMapper, BridgeConnection bridgeConnection) {
		return new BridgeServer(jsonMapper, bridgeConnection);
	}
	
	@Bean
	AiHarnessConnection aiHarness(AcpHarnessClient harnessClient) {
		return new SpringAiHarnessConnection(harnessClient);
	}

	@Bean
	AiHarness aiModel(AiHarnessConnection aiHarness, JsonMapper jsonMapper) {
		return new AiHarness(jsonMapper, aiHarness);
	}

	@Bean
	String plannerPromptTemplate(@Value("classpath:chat/planner-prompt-template.txt") Resource resource) throws IOException {
		try (var inputStream = resource.getInputStream()) {
			return StreamUtils.copyToString(inputStream, StandardCharsets.UTF_8);
		}
	}

	@Bean
	ListenerRuntimeConfig runtimeConfig(ApplicationArguments arguments) {
		return ListenerRuntimeConfig.from(arguments);
	}
	
	@Bean
	ListenerStateStore listenerStateStore(JsonMapper jsonMapper, @Value("${fglistener.runtime.state.path:listener.state.json}") Path statePath) {
		return new FileListenerStateStore(jsonMapper, statePath);
	}

	@Bean
	ListenerState listenerState(ListenerStateStore listenerStateStore) {
		return listenerStateStore.load();
	}

	@Bean(destroyMethod = "close")
	ListenerRuntimeLock listenerRuntimeLock(@Value("${fglistener.runtime.state.path:listener.state.json}") Path statePath) {
		Path absoluteStatePath = statePath.toAbsolutePath().normalize();
		Path lockPath = absoluteStatePath.resolveSibling(absoluteStatePath.getFileName().toString() + ".lock");
		return ListenerRuntimeLock.acquire(lockPath);
	}
	
	@Bean
	ReadTools readTools(JsonMapper jsonMapper, @Value("classpath:read_tools_gm.json") Resource gmReadToolsJson, @Value("classpath:read_tools_player.json") Resource playerReadToolsJson) throws IOException{
		return new ReadTools(
				jsonMapper.readValue(gmReadToolsJson.getContentAsByteArray(), new TypeReference<List<ReadTool>>() {}),
				jsonMapper.readValue(playerReadToolsJson.getContentAsByteArray(), new TypeReference<List<ReadTool>>() {})
				);
	}

	@JacksonMixin(QueryId.class)
	public static abstract class QueryIdMixin {
		@JsonCreator
		public static QueryId fromString(String queryIdString) {
			return null;
		}

	    @JsonValue
	    public abstract String asString();
	}
	
	@Profile("!disable-main-app-runner")
	@Bean
    ApplicationRunner callAiChatProcessor(AiChatProcessor aiChatProcessor, BridgeServer bridgeConnection,
    		ListenerRuntimeConfig runtimeConfig, JsonMapper jsonMapper) {
        return _ -> {
        	if (runtimeConfig.checkMode()) {
        		var bridgeStatus = bridgeConnection.bridgeStatus();
        		String connectedCampaign = bridgeStatus
        				.flatMap(status -> java.util.Optional.ofNullable(status.context()).map(BridgeStatus.Context::campaign))
        				.orElse(null);
        		boolean connected = bridgeStatus
        				.flatMap(status -> java.util.Optional.ofNullable(status.connected()))
        				.orElse(false);
        		Map<String, Object> output = new LinkedHashMap<>();
        		output.put("authentication", "ChatGPT subscription");
        		output.put("connected", connected);
        		output.put("campaign", connectedCampaign);
        		output.put("idle_ai_calls", 0);
        		output.put("worker_mode", "persistent");
        		output.put("campaign_mode", runtimeConfig.campaignMode());
        		System.out.println(jsonMapper.writeValueAsString(output));
        		return;
        	}
        	if (runtimeConfig.onceMode()) {
        		aiChatProcessor.runOnce();
        	} else {
        		aiChatProcessor.startProcessing();
        	}
        };
    }

}
