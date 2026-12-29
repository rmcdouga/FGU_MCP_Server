package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.HexFormat;
import java.util.regex.Pattern;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.ConfigJson;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgExtensionState.FgExtensionStateException;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgExtensionState.FgExtensionStateFactory;

public class FgServerState {

	private final String serverEpoch = HexFormat.of().formatHex(randomBytes(12));
	private static final Pattern SESSION_ID_PATTERN = Pattern.compile("[A-Za-z0-9_-]{1,100}");

	private final FgExtensionStateFactory extensionStateFactory;
	private final ConfigJson configJson;
	private FgExtensionState extensionState = null;
	
	public FgServerState(FgExtensionStateFactory extensionStateFactory, ConfigJson configJson) {
		this.extensionStateFactory = extensionStateFactory;
		this.configJson = configJson;
		super();
	}

	public String token() {
		return configJson.token();
	}
	
	public String serverEpoch() {
		return serverEpoch;
	}

	public void validateIncomingRequest(String token, String sessionId)  {
		checkToken(token);
		checkSessionId(sessionId);
	}

	public void validateIncomingHelloRequest(String token, String sessionId) {
		checkToken(token);
		checkHelloSessionId(sessionId);
	}

	private void checkToken(String token) {
		var expectedToken = token();
		if (token == null || expectedToken == null
				|| !MessageDigest.isEqual(token.getBytes(StandardCharsets.UTF_8),
						expectedToken.getBytes(StandardCharsets.UTF_8))) {
			throw new InvalidTokenException("Invalid pairing token");
		};
	}
	
	private void checkSessionId(String sessionId) {
		if (sessionId == null || !SESSION_ID_PATTERN.matcher(sessionId).matches()) {
			throw new InvalidSessionException("Invalid session or context");
		}
		if (extensionState == null) {
			extensionState = extensionStateFactory.create(sessionId);
		} else {
			try {
				extensionState.checkSession(sessionId);
			} catch (FgExtensionStateException e) {
				throw new InvalidSessionException(e.getMessage(), e);
			}
		}
	}

	private void checkHelloSessionId(String sessionId) {
		if (sessionId == null || !SESSION_ID_PATTERN.matcher(sessionId).matches()) {
			throw new InvalidSessionException("Invalid session or context");
		}
		extensionState = extensionStateFactory.create(sessionId);
	}

	private static byte[] randomBytes(int n) {
	    byte[] b = new byte[n];
	    new SecureRandom().nextBytes(b);
	    return b;
	}
	
	@SuppressWarnings("serial")
	public static class InvalidTokenException extends RuntimeException {

		public InvalidTokenException(String message, Throwable cause) {
			super(message, cause);
		}

		public InvalidTokenException(String message) {
			super(message);
		}

		public InvalidTokenException(Throwable cause) {
			super(cause);
		}
	}

	@SuppressWarnings("serial")
	public static class InvalidSessionException extends RuntimeException {

		public InvalidSessionException(String message, Throwable cause) {
			super(message, cause);
		}

		public InvalidSessionException(String message) {
			super(message);
		}

		public InvalidSessionException(Throwable cause) {
			super(cause);
		}
	}
}
