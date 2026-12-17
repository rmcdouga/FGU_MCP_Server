package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

public enum RequesterRole {
	PLAYER,
	GM;
	
	public String asString() {
		return this.name().toLowerCase();
	}

	private static final RequesterRole[] VALUES = values();
	
	public static RequesterRole from(String role) {
		if (role == null) {
			throw new IllegalArgumentException("Role string cannot be null");
		}
		for (RequesterRole r : VALUES) {
			if (r.asString().equalsIgnoreCase(role)) {
				return r;
			}
		}
		throw new IllegalArgumentException("Unknown role: " + role);
	}
}
