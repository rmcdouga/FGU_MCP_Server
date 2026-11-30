package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import java.util.Objects;

public record SessionIdentity(String serverEpoch, SessionId sessionId) {
	public SessionIdentity {
		Objects.requireNonNull(serverEpoch, "serverEpoch");
		Objects.requireNonNull(sessionId, "sessionId");
		if (serverEpoch.isBlank()) {
			throw new IllegalArgumentException("serverEpoch cannot be blank");
		}
	}

	public boolean matches(SessionIdentity other) {
		return Objects.equals(serverEpoch, other.serverEpoch)
				&& Objects.equals(sessionId, other.sessionId);
	}
}
