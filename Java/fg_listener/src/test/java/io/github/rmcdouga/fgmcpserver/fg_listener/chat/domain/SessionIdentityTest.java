package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class SessionIdentityTest {
	@Test
	void givenMatchingEpochAndSession_thenIdentityMatches() {
		var identity = new SessionIdentity("epoch", SessionId.fromString("session"));

		assertThat(identity.matches(new SessionIdentity("epoch", SessionId.fromString("session")))).isTrue();
	}

	@Test
	void givenDifferentEpochOrSession_thenIdentityDoesNotMatch() {
		var identity = new SessionIdentity("epoch", SessionId.fromString("session"));

		assertThat(identity.matches(new SessionIdentity("new-epoch", SessionId.fromString("session")))).isFalse();
		assertThat(identity.matches(new SessionIdentity("epoch", SessionId.fromString("new-session")))).isFalse();
	}

	@Test
	void givenBlankEpoch_thenCreationFails() {
		assertThatThrownBy(() -> new SessionIdentity(" ", SessionId.fromString("session")))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
