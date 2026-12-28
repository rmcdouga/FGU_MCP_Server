package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;
import tools.jackson.databind.json.JsonMapper;

public class FgBridge implements FgBridgeIn {
	private static final Logger log = LoggerFactory.getLogger(FgBridge.class);

	private final JsonMapper jsonMapper;
	private final FgServerState fgServerState;
	
	public FgBridge(JsonMapper jsonMapper, FgServerState fgServerState) {
		this.jsonMapper = jsonMapper;
		this.fgServerState = fgServerState;
		super();
	}

	@Override
	public String hello(String token, String session, String fgmcp_req, String info) {
		log.info("hello(token={}, session={}, fgmcp_req={}, info={})", token, session, fgmcp_req, info);
		fgServerState.validateIncomingRequest(token, session);
		var response = new HelloResponse(true, 2, fgServerState.serverEpoch(), new HelloResponse.TransportFeatures(true, true));
		log.info("hello() returning {}", response);
		return jsonMapper.writeValueAsString(response);
	}

	@Override
	public String guard(String token, String session, String fgmcp_req, String ai_after) {
		log.info("guard(token={}, session={}, fgmcp_req={}, ai_after={})", token, session, fgmcp_req, ai_after);
		fgServerState.validateIncomingRequest(token, session);
		var response = new GuardResponse(true, fgServerState.serverEpoch());
		log.info("guard() returning {}", response);
		return jsonMapper.writeValueAsString(response);
	}

	@Override
	public String poll(String token, String session, String fgmcp_req, String epoch) {
		// TODO This needs to be implemented.
		throw new UnsupportedOperationException("Not yet implemented.");
	}

	@Override
	public String tick(String token, String session, String fgmcp_req, String ai_after) {
		// TODO This needs to be implemented.
		throw new UnsupportedOperationException("Not yet implemented.");
	}

	@Override
	public String upload(String token, String session, String fgmcp_req, String total, String transfer, String upload,
			String data, String index) {
		// TODO This needs to be implemented.
		throw new UnsupportedOperationException("Not yet implemented.");
	}

	public record HelloRequest(
	        String ruleset,     // "5E"
	        boolean host,       // true
	        String version,     // "0.4.12"
	        String campaign) {} // "SimpleTestCampaign"
	
	public record HelloResponse(
	        boolean ok,
	        int protocol,
	        String serverEpoch,          // JSON: server_epoch
	        TransportFeatures transportFeatures) {  // JSON: transport_features

	    public record TransportFeatures(boolean guard, boolean diagnostics) {}

	    /** Factory for the standard successful hello reply. */
	    public static HelloResponse ok(String serverEpoch) {
	        return new HelloResponse(true, 2, serverEpoch, new TransportFeatures(true, true));
	    }
	}

	public record GuardResponse(boolean ok, String serverEpoch) {}
}
