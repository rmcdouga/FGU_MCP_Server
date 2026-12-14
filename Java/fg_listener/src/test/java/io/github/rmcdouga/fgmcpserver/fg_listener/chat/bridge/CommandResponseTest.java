package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.BridgeConnection;

class CommandResponseTest {

	@Test
	void testIsConfirmed() {
		assertTrue(new CommandResponse(true,
				new CommandResponse.Data(true, false)).isConfirmed());
		assertTrue(new CommandResponse(true,
				new CommandResponse.Data(false, true)).isConfirmed());
		assertFalse(new CommandResponse(false,
				new CommandResponse.Data(false, false)).isConfirmed());
	}

}
