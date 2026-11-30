package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class CampaignLockTest {
	@Test
	void givenAutoMode_thenAnyConnectedCampaignMatches() {
		assertThat(new CampaignLock().matches("AnyCampaign")).isTrue();
	}

	@Test
	void givenLockedCampaign_thenOnlyMatchingCampaignIsAccepted() {
		var lock = CampaignLock.lockedTo("Campaign A");

		assertThat(lock.isLocked()).isTrue();
		assertThat(lock.matches("Campaign A")).isTrue();
		assertThat(lock.matches("Campaign B")).isFalse();
	}

	@Test
	void givenBlankCampaign_thenCreationFails() {
		assertThatThrownBy(() -> CampaignLock.lockedTo(" "))
				.isInstanceOf(IllegalArgumentException.class);
	}
}
