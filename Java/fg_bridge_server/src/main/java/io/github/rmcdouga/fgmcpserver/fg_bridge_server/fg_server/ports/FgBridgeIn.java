package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports;

import org.jspecify.annotations.Nullable;

public interface FgBridgeIn {

	String hello(String token, String session, String fgmcp_req, String info, String recover);

	String guard(String token, String session, String fgmcp_req, String ai_after);

	String poll(String token, String session, String fgmcp_req, String epoch);

	String tick(String token, String session, String fgmcp_req, String ai_after);

	String upload(String token, String session, String fgmcp_req, String total, 
				  String transfer, String upload, String data, String index);
}
