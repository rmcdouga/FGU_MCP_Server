package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ListenerRuntimeLockTest {
	@Test
	void givenExistingLock_whenAcquire_thenFailsFast(@TempDir Path tempDir) {
		var lockPath = tempDir.resolve("listener.state.json.lock");

		try (var ignored = ListenerRuntimeLock.acquire(lockPath)) {
			assertThatThrownBy(() -> ListenerRuntimeLock.acquire(lockPath))
					.isInstanceOf(IllegalStateException.class)
					.hasMessageContaining("already running");
		}
	}

	@Test
	void givenReleasedLock_whenAcquireAgain_thenSucceeds(@TempDir Path tempDir) {
		var lockPath = tempDir.resolve("listener.state.json.lock");

		try (var first = ListenerRuntimeLock.acquire(lockPath)) {
			// close by try-with-resources
		}

		try (var second = ListenerRuntimeLock.acquire(lockPath)) {
			// acquired successfully
		}
	}
}
