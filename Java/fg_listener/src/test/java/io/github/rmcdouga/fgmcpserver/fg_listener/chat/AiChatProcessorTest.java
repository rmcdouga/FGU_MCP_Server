package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CampaignLock;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatRetriever;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;

@ExtendWith(MockitoExtension.class)
class AiChatProcessorTest {
	
	@Mock AiModel mockAiModel;
	
	@Test
	void givenCampaignLockMismatch_whenRunOnce_thenPollIsSkipped() {
		var retriever = new FakeRetriever(
				Optional.of(new ChatRetriever.BridgeStatus(
						"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
						new ChatRetriever.BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 0, 0)),
				Optional.empty());
		var stateStore = new RecordingStateStore();
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			var processor = new AiChatProcessor(retriever, executor, mockAiModel,
					ListenerState.empty(), stateStore, CampaignLock.lockedTo("Campaign B"));

			processor.runOnce();
		}

		assertThat(retriever.pollCalled).isFalse();
		assertThat(stateStore.lastSaved).isNull();
	}

	@Test
	void givenSessionMismatchInQueryBatch_whenRunOnce_thenStateResetsToInitialCursor() {
		var retriever = new FakeRetriever(
				Optional.of(new ChatRetriever.BridgeStatus(
						"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
						new ChatRetriever.BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 1, 5)),
				Optional.of(new ChatRetriever.QueryBatch(List.of(), 10, false, "epoch-b", SessionId.fromString("session-b"))));
		var stateStore = new RecordingStateStore();
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			var processor = new AiChatProcessor(retriever, executor, mockAiModel,
					ListenerState.empty(), stateStore, new CampaignLock());

			processor.runOnce();
		}

		assertThat(stateStore.lastSaved).isNotNull();
		assertThat(stateStore.lastSaved.cursor()).isEqualTo(CursorLocation.fromInteger(5));
		assertThat(stateStore.lastSaved.campaign()).isEqualTo("Campaign A");
	}

	@Test
	void givenMatchingSession_whenRunOnce_thenCursorAdvancesToBatchCursor() {
		var retriever = new FakeRetriever(
				Optional.of(new ChatRetriever.BridgeStatus(
						"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
						new ChatRetriever.BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 1, 2)),
				Optional.of(new ChatRetriever.QueryBatch(
						List.of(new ChatRetriever.QueryBatch.QueryEntry(
								"instructions",
								new ChatRetriever.QueryBatch.ChatRequest(QueryId.fromString("session-a:chat:3"),
										"Q", "GM", "gm", "public_spoiler_free", "", "Campaign A", "5E"),
								"wrapped", 3)),
						8, false, "epoch-a", SessionId.fromString("session-a"))));
		var stateStore = new RecordingStateStore();
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			var processor = new AiChatProcessor(retriever, executor, mockAiModel,
					ListenerState.empty(), stateStore, new CampaignLock());

			processor.runOnce();
		}

		assertThat(stateStore.lastSaved).isNotNull();
		assertThat(stateStore.lastSaved.cursor()).isEqualTo(CursorLocation.fromInteger(8));
	}

	private static final class RecordingStateStore implements ListenerStateStore {
		private ListenerState lastSaved;

		@Override
		public ListenerState load() {
			return ListenerState.empty();
		}

		@Override
		public void save(ListenerState state) {
			lastSaved = state;
		}
	}

	private static final class FakeRetriever implements ChatRetriever {
		private final Optional<BridgeStatus> status;
		private final Optional<QueryBatch> queryBatch;
		private boolean pollCalled;

		private FakeRetriever(Optional<BridgeStatus> status, Optional<QueryBatch> queryBatch) {
			this.status = status;
			this.queryBatch = queryBatch;
		}

		@Override
		public Optional<BridgeStatus> bridgeStatus() {
			return status;
		}

		@Override
		public Optional<QueryBatch> pollForChatEvents(CursorLocation cursor, Duration waitTime) {
			pollCalled = true;
			return queryBatch;
		}

		@Override
		public Optional<CommandResponse> bridgeCommand(BridgeCommand bridgeCommand) {
			return Optional.empty();
		}
	}
}
