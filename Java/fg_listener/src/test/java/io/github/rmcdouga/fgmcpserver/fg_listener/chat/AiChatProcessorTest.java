package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiHarness.AiResponse;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CampaignLock;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.BridgeConnection;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;

@ExtendWith(MockitoExtension.class)
class AiChatProcessorTest {
	
	@Mock AiHarness mockAiModel;
	@Mock(answer = Answers.RETURNS_SELF) AiHarness.PromptBuilder mockPromptBuilder;
	@Mock(answer = Answers.RETURNS_SELF) AiHarness.PromptBuilder.MessagesBuilder mockMessagesBuilder;
	@Mock AiResponse mockAiResponse;
	
	@Test
	void givenCampaignLockMismatch_whenRunOnce_thenPollIsSkipped() {
		var retriever = new FakeRetriever(
				Optional.of(new BridgeConnection.BridgeStatus(
						"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
						new BridgeConnection.BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 0, 0)),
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
				Optional.of(new BridgeConnection.BridgeStatus(
						"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
						new BridgeConnection.BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 1, 5)),
				Optional.of(new BridgeConnection.QueryBatch(List.of(), 10, false, "epoch-b", SessionId.fromString("session-b"))));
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
		when(mockAiModel.promptBuilder()).thenReturn(mockPromptBuilder);
		when(mockPromptBuilder.messages()).thenReturn(mockMessagesBuilder);
		when(mockMessagesBuilder.build()).thenReturn(mockPromptBuilder);
		when(mockPromptBuilder.sendPrompt(any())).thenReturn(mockAiResponse);
//		when(mockAiResponse.responseText()).thenReturn("AI response text");
		
		var retriever = new FakeRetriever(
				// Fake call to bridgeStatus() to return a BridgeStatus
				Optional.of(new BridgeConnection.BridgeStatus(
						"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
						new BridgeConnection.BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 1, 2)),
				// Fake call to pollForChatEvents() to return a QueryBatch with a single query
				Optional.of(new BridgeConnection.QueryBatch(
						List.of(new BridgeConnection.QueryBatch.QueryEntry(
								"instructions",
								new BridgeConnection.QueryBatch.ChatRequest(QueryId.fromString("session-a:chat:3"),
										"Q", "GM", "gm", "public_spoiler_free", "", "Campaign A", "5E"),
								"wrapped", 3)),
						8, false, "epoch-a", SessionId.fromString("session-a"))),
				// Fake call to bridgeCommand() to return a CommandResponse
				Optional.of(new BridgeConnection.CommandResponse(true, new BridgeConnection.CommandResponse.Data(true)))
				);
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

	private static final class FakeRetriever implements BridgeConnection {
		private final Optional<BridgeStatus> status;
		private final Optional<QueryBatch> queryBatch;
		private final Optional<CommandResponse> commandResponse;
		private boolean pollCalled = false;
		private boolean bridgeCommandCalled = false;
		

		private FakeRetriever(Optional<BridgeStatus> status, Optional<QueryBatch> queryBatch) {
			this(status, queryBatch, Optional.empty());
		}

		private FakeRetriever(Optional<BridgeStatus> status, Optional<QueryBatch> queryBatch, Optional<CommandResponse> commandResponse) {
			this.status = status;
			this.queryBatch = queryBatch;
			this.commandResponse = commandResponse;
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
			bridgeCommandCalled = true;
			return commandResponse;
		}
	}
}
