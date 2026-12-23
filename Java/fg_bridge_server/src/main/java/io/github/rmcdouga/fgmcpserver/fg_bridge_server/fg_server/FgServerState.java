package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import java.security.SecureRandom;
import java.util.HexFormat;

public class FgServerState {

	private final String SERVER_EPOCH = HexFormat.of().formatHex(randomBytes(12));

	private static byte[] randomBytes(int n) {
	    byte[] b = new byte[n];
	    new SecureRandom().nextBytes(b);
	    return b;
	}

	/**
	 * @param epoch epoch passed in from the extension.
	 * @return true if epoch is current, false if epoch is different.
	 */
	public boolean checkServerEpoch(String epoch) {
		return SERVER_EPOCH.equals(epoch);
	}

	public String serverEpoch() {
		return SERVER_EPOCH;
	}
}
