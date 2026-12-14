package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;

class BridgeStatusTest {

	@Test
	void testBridgeStatusPrefersQueryStartCursorOverEventCursor() {
		BridgeStatus underTest = new BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeStatus.Context("ruleset", true, "version", "campaign"), 5, 10, 7);

		assertEquals(7, underTest.initialCursor().asInteger());
	}

	@Test
	void testIsBridgeUp_Up() {
		BridgeStatus underTest = new BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeStatus.Context("ruleset", true, "version", "campaign"), 5, 10);
		
		assertTrue(underTest.isBridgeUp());
	}

	@Test
	void testIsBridgeUp_NotConnected() {
		BridgeStatus underTest = new BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", false, SessionId.fromString("session-id"), 123.45,
				new BridgeStatus.Context(null, null, null, null), 5, 10);
		
		assertFalse(underTest.isBridgeUp());
	}

	@Test
	void testIsBridgeUp_NoHost() {
		BridgeStatus underTest = new BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeStatus.Context(null, null, null, null), 5, 10);
		
		assertFalse(underTest.isBridgeUp());
	}

	@ParameterizedTest
	@CsvSource({
		"campaign,true",
		"other,false"
	})
	void testIsBridgeUp_Campaign(String campaign, boolean expectedResult) {
		BridgeStatus underTest = new BridgeStatus(
				"0.5.2", 2, "edd009ed1bd08b53cffc72f1", true, SessionId.fromString("session-id"), 123.45,
				new BridgeStatus.Context("ruleset", true, "version", "campaign"), 5, 10);
		
		assertEquals(expectedResult, underTest.isBridgeUp(campaign));
	}

}
