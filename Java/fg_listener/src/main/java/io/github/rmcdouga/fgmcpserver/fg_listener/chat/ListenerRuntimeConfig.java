package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.util.List;

import org.springframework.boot.ApplicationArguments;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CampaignLock;

public record ListenerRuntimeConfig(
		boolean checkMode,
		boolean onceMode,
		CampaignLock campaignLock
) {
	public static ListenerRuntimeConfig from(ApplicationArguments args) {
		boolean checkMode = args.containsOption("check");
		boolean onceMode = args.containsOption("once");
		CampaignLock campaignLock = campaignLockFrom(args);
		return new ListenerRuntimeConfig(checkMode, onceMode, campaignLock);
	}

	private static CampaignLock campaignLockFrom(ApplicationArguments args) {
		List<String> values = args.getOptionValues("campaign");
		if (values == null || values.isEmpty()) {
			return new CampaignLock();
		}
		String campaign = values.getFirst();
		if (campaign == null || campaign.isBlank()) {
			throw new IllegalArgumentException("--campaign requires a non-blank value");
		}
		return CampaignLock.lockedTo(campaign);
	}

	public String campaignMode() {
		return campaignLock.isLocked() ? "locked" : "auto";
	}
}
