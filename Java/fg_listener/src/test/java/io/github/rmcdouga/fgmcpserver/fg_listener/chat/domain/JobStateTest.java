package io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class JobStateTest {
	@Test
	void givenInterruptedState_thenShutdownRecoveryIsUncertain() {
		assertThat(JobState.RUNNING.recoverAfterShutdown()).isEqualTo(JobState.UNCERTAIN);
		assertThat(JobState.APPLYING.recoverAfterShutdown()).isEqualTo(JobState.UNCERTAIN);
		assertThat(JobState.POSTING.recoverAfterShutdown()).isEqualTo(JobState.UNCERTAIN);
	}

	@Test
	void givenStableState_thenShutdownRecoveryPreservesState() {
		assertThat(JobState.QUEUED.recoverAfterShutdown()).isEqualTo(JobState.QUEUED);
		assertThat(JobState.DONE.recoverAfterShutdown()).isEqualTo(JobState.DONE);
		assertThat(JobState.FAILED.recoverAfterShutdown()).isEqualTo(JobState.FAILED);
		assertThat(JobState.UNCERTAIN.recoverAfterShutdown()).isEqualTo(JobState.UNCERTAIN);
	}
}
