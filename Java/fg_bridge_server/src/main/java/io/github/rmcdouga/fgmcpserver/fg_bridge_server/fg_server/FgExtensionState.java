package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

public record FgExtensionState(String sessionId) {

	// Check the state of the extension by comparing the sessionId with the one stored in the extension state.
	public void checkSession(String otherSessionId) throws FgExtensionStateException {
		if (!sessionId.equals(otherSessionId)) {
			throw new FgExtensionStateException("Unknown FG session; reconnect with /fgmcp start");
		}
	}
	
	public interface FgExtensionStateFactory {
		FgExtensionState create(String sessionId);
	}
	
	@SuppressWarnings("serial")
	public static class FgExtensionStateException extends Exception {

		public FgExtensionStateException(String message, Throwable cause) {
			super(message, cause);
		}

		public FgExtensionStateException(String message) {
			super(message);
		}

		public FgExtensionStateException(Throwable cause) {
			super(cause);
		}
		
	}
}
