package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

public enum JobState {
	QUEUED,
	RUNNING,
	APPLYING,
	POSTING,
	DONE,
	FAILED,
	UNCERTAIN;

	public boolean isInterrupted() {
		return this == RUNNING || this == APPLYING || this == POSTING;
	}

	public JobState recoverAfterShutdown() {
		return isInterrupted() ? UNCERTAIN : this;
	}
}
