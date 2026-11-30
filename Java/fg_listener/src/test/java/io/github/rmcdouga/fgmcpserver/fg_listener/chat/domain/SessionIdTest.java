package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SessionIdTest {
	@Test
	void givenNullSessionId_thenCreationFails() {
		assertThatThrownBy(() -> SessionId.fromString(null))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
