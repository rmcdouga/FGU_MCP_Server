package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import java.security.SecureRandom;
import java.util.HexFormat;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgExtensionState.FgExtensionStateException;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgExtensionState.FgExtensionStateFactory;

public class FgServerState {

	private final String serverEpoch = HexFormat.of().formatHex(randomBytes(12));

	private final FgExtensionStateFactory extensionStateFactory;
	private FgExtensionState extensionState = null;
	
	public FgServerState(FgExtensionStateFactory extensionStateFactory) {
		this.extensionStateFactory = extensionStateFactory;
		super();
	}

	public String serverEpoch() {
		return serverEpoch;
	}

	public void validateIncomingRequest(String epoch, String sessionId) throws FgServerStateException {
		checkServerEpoch(epoch);
		checkSessionId(sessionId);
	}

	private void checkServerEpoch(String epoch) throws FgServerStateException {
		if (!serverEpoch.equals(epoch)) {
			throw new FgServerStateException("stale client — force reconnect");
		};
	}

	private void checkSessionId(String sessionId) throws FgServerStateException {
		if (extensionState == null) {
			extensionState = extensionStateFactory.create(sessionId);
		} else {
			try {
				extensionState.checkSession(sessionId);
			} catch (FgExtensionStateException e) {
				throw new FgServerStateException(e.getMessage(), e);
			}
		}
	}

	private static byte[] randomBytes(int n) {
	    byte[] b = new byte[n];
	    new SecureRandom().nextBytes(b);
	    return b;
	}
	
	@SuppressWarnings("serial")
	public static class FgServerStateException extends Exception {

		public FgServerStateException(String message, Throwable cause) {
			super(message, cause);
		}

		public FgServerStateException(String message) {
			super(message);
		}

		public FgServerStateException(Throwable cause) {
			super(cause);
		}
	}
}
