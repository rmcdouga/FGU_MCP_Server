package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

import java.time.Duration;
import java.util.Optional;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.BridgeConnection;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public class BridgeServer {
	private final JsonMapper jsonMapper;
	private final BridgeConnection bridgeConnection;
	
	
	public BridgeServer(JsonMapper jsonMapper, BridgeConnection bridgeConnection) {
		this.jsonMapper = jsonMapper;
		this.bridgeConnection = bridgeConnection;
		super();
	}

	public Optional<BridgeStatus> bridgeStatus() {
		return bridgeConnection.bridgeStatus()
							   .map(json -> {
								   try {
									   return jsonMapper.readValue(json, BridgeStatus.class);
								   } catch (JacksonException e) {
									   throw new BridgeServerException("Failed to parse bridge status JSON: " + json, e);
								   }
							   });
	}
	
	
	public Optional<QueryBatch> pollForChatEvents(CursorLocation cursor, Duration waitTime) {
		return bridgeConnection.pollForChatEvents(cursor.asInteger(), waitTime)
							   .map(json -> {
								   try {
									   return jsonMapper.readValue(json, QueryBatch.class);
								   } catch (JacksonException e) {
									   throw new BridgeServerException("Failed to parse chat events JSON: " + json, e);
								   }
							   });
	}

	

	public Optional<CommandResponse> bridgeCommand(BridgeCommand bridgeCommand) {
		return bridgeConnection.bridgeCommand(jsonMapper.writeValueAsString(bridgeCommand))
							   .map(json -> {
								   try {
									   return jsonMapper.readValue(json, CommandResponse.class);
								   } catch (JacksonException e) {
									   throw new BridgeServerException("Failed to parse command response JSON: " + json, e);
								   }
							   });
	}
	
	@SuppressWarnings("serial")
	public static class BridgeServerException extends RuntimeException {
		public BridgeServerException(String message) {
			super(message);
		}
		public BridgeServerException(String message, Throwable cause) {
			super(message, cause);
		}
	}
}
