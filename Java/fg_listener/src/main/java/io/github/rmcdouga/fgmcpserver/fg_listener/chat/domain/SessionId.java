package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

public record SessionId(String sessionId) {
	public static SessionId fromString(String sessionId) {
		if (sessionId == null) {
			throw new IllegalArgumentException("Session ID cannot be null");
		}
		return new SessionId(sessionId);
	}
	public String asString() {
		return sessionId;
	}
}
