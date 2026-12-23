package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FgServerStateTest {

	private FgServerState underTest = new FgServerState();
	
	@Test
	void testCheckServerEpoch_Success() {
		var epoch = underTest.serverEpoch();
		assertThat(underTest.checkServerEpoch(epoch)).as("Expected server epoch to match")
												 	 .isTrue();
	}

	@Test
	void testCheckServerEpoch_Failure() {
		var epoch = "foo";
		assertThat(underTest.checkServerEpoch(epoch)).as("Expected server epoch to not match")
												 	 .isFalse();	
	}
}
