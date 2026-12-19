package io.github.rmcdouga.fgmcpserver.fg_listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.Duration;
import java.util.Optional;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiChatProcessor;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.AdapterMockData;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.AiHarnessConnection;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.BridgeConnection;

/**
 * Test that exercises the FgListenerApplication context with mocked ChatRetriever and AiHarness beans.  
 * This is a sociable test that verifies that the application functionality by mocking any outside dependencies
 * (thus avoiding any side effects and controlling any inputs).  
 */
@SpringBootTest(webEnvironment = WebEnvironment.NONE, 
				classes = FgListenerApplication.class,
				properties = { "fglistener.runtime.state.path=fglistenerapplicationsociabletest.listener.state.json",	// So this test doesn't interfere with the main app's listener.state.json
//						   "logging.level.io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.SpringAiHarnessAiHarness=DEBUG",
//						   "logging.level.io.github.rmcdouga.fgmcpserver.fg_listener.chat.AiModel=DEBUG",							   
							 }, 
				args = {"--once", "--campaign=SimpleTestCampaign" } 
				)
@ActiveProfiles({ "disable-main-app-runner"})
@ExtendWith(MockitoExtension.class)
class FgListenerApplicationSociableTest {
	private static final String EPOCH = "45e913d2e607dad3da96e4f2";
	private static final String SESSION_ID = "1794602634-294694";

	private static final AdapterMockData mockAdapterData = new AdapterMockData(EPOCH, SESSION_ID);

	@MockitoBean BridgeConnection mockBridgeConnection;
	@MockitoBean AiHarnessConnection mockAiHarnessConnection;
	@Captor ArgumentCaptor<SessionId> sessionIdCaptor;
	
	@Test
	void testChatMessages(@Autowired AiChatProcessor aiChatProcessor) {
		// Arrange
		when(mockBridgeConnection.bridgeStatus()).thenReturn(Optional.of(mockAdapterData.bridge().serverStatusResponseSuccess()));
		when(mockBridgeConnection.pollForChatEvents(anyInt(), any(Duration.class))).thenReturn(Optional.of(mockAdapterData.bridge().chatEventsResponseSuccessWithEntries()));
		when(mockBridgeConnection.bridgeCommand(anyString())).thenReturn(Optional.of(mockAdapterData.bridge().commandChatReplyResponseSuccess()));
		when(mockAiHarnessConnection.sendPrompt(sessionIdCaptor.capture(), any())).thenReturn(mockAdapterData.aiHarness().aiHarnessMockResponse());
		
		// Act
		aiChatProcessor.runOnce();
		
		// Assert
		verify(mockBridgeConnection).bridgeStatus();
		verify(mockBridgeConnection).pollForChatEvents(anyInt(), any(Duration.class));
		verify(mockBridgeConnection).bridgeCommand(anyString());
		verify(mockAiHarnessConnection).sendPrompt(any(), any());
		
		assertThat(sessionIdCaptor.getValue()).isEqualTo(mockAdapterData.sessionId());
	}

}
