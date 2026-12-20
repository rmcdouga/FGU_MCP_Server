package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

public class FgBridge implements FgBridgeIn {

	@Override
	public String hello(String token, String session, String _fgmcp_req, String info) {
		// TODO This needs to be implemented.
		return null;
	}

	@Override
	public String guard(String token, String session, String _fgmcp_req, String ai_after) {
		// TODO This needs to be implemented.
		return null;
	}

}
