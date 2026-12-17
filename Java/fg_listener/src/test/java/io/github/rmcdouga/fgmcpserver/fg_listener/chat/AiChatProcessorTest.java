package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Answers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiChatProcessor.ReadTools;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiHarness.AiResponse;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.BridgeServer;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.BridgeStatus;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.CommandResponse;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.QueryBatch;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CampaignLock;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.RequesterRole;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;

@ExtendWith(MockitoExtension.class)
class AiChatProcessorTest {
	
	@Mock BridgeServer mockBridgeServer;
	@Mock AiHarness mockAiModel;
	@Mock(answer = Answers.RETURNS_SELF) AiHarness.PromptBuilder mockPromptBuilder;
	@Mock(answer = Answers.RETURNS_SELF) AiHarness.PromptBuilder.MessagesBuilder mockMessagesBuilder;
	@Mock AiResponse mockAiResponse;
	
	@Test
	void givenCampaignLockMismatch_whenRunOnce_thenPollIsSkipped() {
		// Arrange
		when(mockBridgeServer.bridgeStatus()).thenReturn(Optional.of(new BridgeStatus(
				"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
				new BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 0, 0)));
		var stateStore = new RecordingStateStore();
		
		// Act
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			var processor = new AiChatProcessor(mockBridgeServer, executor, mockAiModel,
					ListenerState.empty(), stateStore, CampaignLock.lockedTo("Campaign B"), new ReadTools(List.of(), List.of()));

			processor.runOnce();
		}

		// Assert
		verify(mockBridgeServer, never()).pollForChatEvents(any(), any());
		assertThat(stateStore.lastSaved).isNull();
	}

	@Test
	void givenSessionMismatchInQueryBatch_whenRunOnce_thenStateResetsToInitialCursor() {
		// Arrange
		when(mockBridgeServer.bridgeStatus()).thenReturn(Optional.of(new BridgeStatus(
				"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
				new BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 1, 5)));
		when(mockBridgeServer.pollForChatEvents(any(), any())).thenReturn(Optional.of(new QueryBatch(
				List.of(), 5, false, "epoch-b", SessionId.fromString("session-b"))));
		var stateStore = new RecordingStateStore();
		
		// Act
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			var processor = new AiChatProcessor(mockBridgeServer, executor, mockAiModel,
					ListenerState.empty(), stateStore, new CampaignLock(), new ReadTools(List.of(), List.of()));

			processor.runOnce();
		}

		// Assert
		assertThat(stateStore.lastSaved).isNotNull();
		assertThat(stateStore.lastSaved.cursor()).isEqualTo(CursorLocation.fromInteger(5));
		assertThat(stateStore.lastSaved.campaign()).isEqualTo("Campaign A");
	}

	@Test
	void givenMatchingSession_whenRunOnce_thenCursorAdvancesToBatchCursor() {
		// Arrange
		when(mockAiModel.promptBuilder()).thenReturn(mockPromptBuilder);
		when(mockPromptBuilder.messages()).thenReturn(mockMessagesBuilder);
		when(mockMessagesBuilder.build()).thenReturn(mockPromptBuilder);
		when(mockPromptBuilder.sendPrompt(any())).thenReturn(mockAiResponse);
//		when(mockAiResponse.responseText()).thenReturn("AI response text");
		when(mockBridgeServer.bridgeStatus()).thenReturn(Optional.of(new BridgeStatus(
				"0.5.2", 2, "epoch-a", true, SessionId.fromString("session-a"), 1.0,
				new BridgeStatus.Context("5E", true, "0.5.2", "Campaign A"), 0, 1, 2)));
		when(mockBridgeServer.pollForChatEvents(any(), any())).thenReturn(Optional.of(new QueryBatch(
				List.of(new QueryBatch.QueryEntry(
						"instructions",
						new QueryBatch.ChatRequest(QueryId.fromString("session-a:chat:3"),
								"Q", "GM", RequesterRole.GM, "public_spoiler_free", "", "Campaign A", "5E"),
						"wrapped", 3)),
				8, false, "epoch-a", SessionId.fromString("session-a"))));
		when(mockBridgeServer.bridgeCommand(any()))
			.thenReturn(Optional.of(new CommandResponse(true, new CommandResponse.Data(true))));
		var stateStore = new RecordingStateStore();
		
		// Act
		try (var executor = Executors.newVirtualThreadPerTaskExecutor()) {
			var processor = new AiChatProcessor(mockBridgeServer, executor, mockAiModel,
					ListenerState.empty(), stateStore, new CampaignLock(), new ReadTools(List.of(), List.of()));

			processor.runOnce();
		}

		// Assert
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
}
