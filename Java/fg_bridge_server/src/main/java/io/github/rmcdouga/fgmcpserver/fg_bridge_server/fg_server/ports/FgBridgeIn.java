package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports;

public interface FgBridgeIn {

	String hello(String token, String session, String fgmcp_req, String info);

	String guard(String token, String session, String fgmcp_req, String ai_after);

	String poll(String token, String session, String fgmcp_req, String epoch);

}
