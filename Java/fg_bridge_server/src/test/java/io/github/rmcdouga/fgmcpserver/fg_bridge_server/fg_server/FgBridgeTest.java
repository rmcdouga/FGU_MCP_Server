package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.json.JSONException;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.skyscreamer.jsonassert.JSONAssert;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.json.JsonTest;

import tools.jackson.databind.json.JsonMapper;

@JsonTest
@ExtendWith(MockitoExtension.class)
class FgBridgeTest {

	private final FgBridge underTest;
	private final FgServerState fgServerState;
	
	public FgBridgeTest(@Autowired JsonMapper jsonMapper, @Mock FgServerState fgServerState) {
		this.fgServerState = fgServerState;
		this.underTest = new FgBridge(jsonMapper, fgServerState);
		super();
	}

	@Test
	void testHello_Success() throws Exception {
		String expected = "{\"ok\":true,\"protocol\":2,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\",\"transport_features\":{\"guard\":true,\"diagnostics\":true}}";
		when(fgServerState.serverEpoch()).thenReturn("eaf6c28a9adb516b8c234feb");
		
		String result = underTest.hello("1234567890", "session-1", null, "{\"ruleset\":\"5E\",\"host\":true,\"version\":\"0.4.12\",\"campaign\":\"SimpleTestCampaign\"}");
		
		verify(fgServerState).serverEpoch();
		IO.println(result);
		JSONAssert.assertEquals(expected, result, true);
	}

	@Test
	void testGuard_Success() throws Exception {
		String token = "1234567890";
		String session = "session-1";
		String expected = "{\"ok\":true,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\"}";
		when(fgServerState.serverEpoch()).thenReturn("eaf6c28a9adb516b8c234feb");

		String result = underTest.guard(token, session, "1-15", "0");

		verify(fgServerState).validateIncomingRequest(token, session);
		verify(fgServerState).serverEpoch();
		JSONAssert.assertEquals(expected, result, true);
	}

	@Test
	void testGuard_InvalidToken() {
		String token = "wrong-token";
		String session = "session-1";
		doThrow(new FgServerState.InvalidTokenException("token mismatch")).when(fgServerState).validateIncomingRequest(token, session);

		assertThrows(FgServerState.InvalidTokenException.class, () -> underTest.guard(token, session, "1-15", "0"));
		verify(fgServerState).validateIncomingRequest(token, session);
		verify(fgServerState, never()).serverEpoch();
	}

	@Disabled("Not yet implemented")
	@Test
	void testPoll() {
		fail("Not yet implemented");
	}

	@Disabled("Not yet implemented")
	@Test
	void testTick() {
		fail("Not yet implemented");
	}

	@Disabled("Not yet implemented")
	@Test
	void testUpload() {
		fail("Not yet implemented");
	}

}
