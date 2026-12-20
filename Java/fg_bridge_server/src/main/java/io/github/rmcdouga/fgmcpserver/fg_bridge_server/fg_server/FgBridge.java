package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

public class FgBridge implements FgBridgeIn {

	@Override
	public String hello(String token, String session, String fgmcp_req, String info) {
		// TODO This needs to be implemented.
		throw new UnsupportedOperationException("Not yet implemented.");
	}

	@Override
	public String guard(String token, String session, String fgmcp_req, String ai_after) {
		// TODO This needs to be implemented.
		throw new UnsupportedOperationException("Not yet implemented.");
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

}
