package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import java.util.Optional;

public record CampaignLock(Optional<String> campaign) {
	public CampaignLock {
		campaign = campaign == null ? Optional.empty() : campaign;
		campaign.ifPresent(name -> {
			if (name.isBlank()) {
				throw new IllegalArgumentException("Campaign lock cannot be blank");
			}
		});
	}

	public CampaignLock() {
		this(Optional.empty());
	}

	public static CampaignLock lockedTo(String campaign) {
		return new CampaignLock(Optional.of(campaign));
	}

	public boolean isLocked() {
		return campaign.isPresent();
	}

	public boolean matches(String connectedCampaign) {
		return campaign.isEmpty()
				|| campaign.orElseThrow().equals(connectedCampaign);
	}
}
