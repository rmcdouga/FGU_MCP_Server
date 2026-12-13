package io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;

class BridgeConnectionTest {

	@Test
	void testCommandResponseIsConfirmedWhenDeliveredOrDuplicate() {
		assertTrue(new BridgeConnection.CommandResponse(true,
				new BridgeConnection.CommandResponse.Data(true, false)).isConfirmed());
		assertTrue(new BridgeConnection.CommandResponse(true,
				new BridgeConnection.CommandResponse.Data(false, true)).isConfirmed());
		assertFalse(new BridgeConnection.CommandResponse(false,
				new BridgeConnection.CommandResponse.Data(false, false)).isConfirmed());
	}

	@Test
	void testBridgeStatusPrefersQueryStartCursorOverEventCursor() {
		BridgeConnection.BridgeStatus underTest = new BridgeConnection.BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeConnection.BridgeStatus.Context("ruleset", true, "version", "campaign"), 5, 10, 7);

		assertEquals(7, underTest.initialCursor().asInteger());
	}

	@Test
	void testIsBridgeUp_Up() {
		BridgeConnection.BridgeStatus underTest = new BridgeConnection.BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeConnection.BridgeStatus.Context("ruleset", true, "version", "campaign"), 5, 10);
		
		assertTrue(underTest.isBridgeUp());
	}

	@Test
	void testIsBridgeUp_NotConnected() {
		BridgeConnection.BridgeStatus underTest = new BridgeConnection.BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", false, SessionId.fromString("session-id"), 123.45,
				new BridgeConnection.BridgeStatus.Context(null, null, null, null), 5, 10);
		
		assertFalse(underTest.isBridgeUp());
	}

	@Test
	void testIsBridgeUp_NoHost() {
		BridgeConnection.BridgeStatus underTest = new BridgeConnection.BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeConnection.BridgeStatus.Context(null, null, null, null), 5, 10);
		
		assertFalse(underTest.isBridgeUp());
	}

	@ParameterizedTest
	@CsvSource({
		"campaign,true",
		"other,false"
	})
	void testIsBridgeUp_Campaign(String campaign, boolean expectedResult) {
		BridgeConnection.BridgeStatus underTest = new BridgeConnection.BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeConnection.BridgeStatus.Context("ruleset", true, "version", "campaign"), 5, 10);
		
		assertEquals(expectedResult, underTest.isBridgeUp(campaign));
	}
}
