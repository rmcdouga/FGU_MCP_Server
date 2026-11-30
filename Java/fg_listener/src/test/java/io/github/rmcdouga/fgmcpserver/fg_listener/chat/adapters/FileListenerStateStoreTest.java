package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ListenerState;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.JobState;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionIdentity;
import tools.jackson.databind.json.JsonMapper;

class FileListenerStateStoreTest {
	@Test
	void givenMissingStateFile_whenLoad_thenReturnsEmptyState(@TempDir Path tempDir) {
		var statePath = tempDir.resolve("listener.state.json");
		var underTest = new FileListenerStateStore(new JsonMapper(), statePath);

		var loaded = underTest.load();

		assertThat(loaded).isEqualTo(ListenerState.empty());
	}

	@Test
	void givenPersistedState_whenLoad_thenInterruptedJobsBecomeUncertain(@TempDir Path tempDir) {
		var statePath = tempDir.resolve("listener.state.json");
		var underTest = new FileListenerStateStore(new JsonMapper(), statePath);
		var queryId = QueryId.fromString("session-a:chat:7");
		var state = new ListenerState(
				new SessionIdentity("epoch-a", SessionId.fromString("session-a")),
				"Campaign A",
				CursorLocation.fromInteger(9),
				List.of(
						new ListenerState.Job(JobState.RUNNING, request(queryId)),
						new ListenerState.Job(JobState.APPLYING, request(queryId)),
						new ListenerState.Job(JobState.POSTING, request(queryId)),
						new ListenerState.Job(JobState.DONE, request(queryId))));

		underTest.save(state);
		var loaded = underTest.load();

		assertThat(loaded.cursor()).isEqualTo(CursorLocation.fromInteger(9));
		assertThat(loaded.jobs())
				.extracting(ListenerState.Job::state)
				.containsExactly(JobState.UNCERTAIN, JobState.UNCERTAIN, JobState.UNCERTAIN, JobState.DONE);
	}

	@Test
	void givenState_whenSave_thenStateFileIsWritten(@TempDir Path tempDir) {
		var statePath = tempDir.resolve("listener.state.json");
		var underTest = new FileListenerStateStore(new JsonMapper(), statePath);

		underTest.save(ListenerState.empty());

		assertThat(statePath).exists();
	}

	private static ListenerState.JobRequest request(QueryId queryId) {
		return new ListenerState.JobRequest(queryId, "Q?", "GM", "gm", "public_spoiler_free", "", "Campaign A", "5E");
	}
}
