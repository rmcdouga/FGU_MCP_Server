package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.DefaultApplicationArguments;

class ListenerRuntimeConfigTest {
	@Test
	void givenFlagsAndCampaign_whenParsed_thenConfigMatches() {
		var config = ListenerRuntimeConfig.from(new DefaultApplicationArguments("--check", "--once", "--campaign=LockedCampaign"));

		assertThat(config.checkMode()).isTrue();
		assertThat(config.onceMode()).isTrue();
		assertThat(config.campaignLock().isLocked()).isTrue();
		assertThat(config.campaignLock().campaign()).contains("LockedCampaign");
		assertThat(config.campaignMode()).isEqualTo("locked");
	}

	@Test
	void givenNoCampaign_whenParsed_thenCampaignModeIsAuto() {
		var config = ListenerRuntimeConfig.from(new DefaultApplicationArguments());

		assertThat(config.campaignLock().isLocked()).isFalse();
		assertThat(config.campaignMode()).isEqualTo("auto");
	}
}
