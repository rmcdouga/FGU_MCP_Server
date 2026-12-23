package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;

import org.junit.jupiter.api.Test;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgServerState.FgServerStateException;


class FgServerStateTest {

	private FgServerState underTest = new FgServerState(FgExtensionState::new);

	@Test
	void testValidateIncomingRequest_SuccessNoSession() {
		var epoch = underTest.serverEpoch();
		var sessionId = "foo";
		assertThatNoException().as("No exception should be thrown when validating a request with a good epoch and no session")
							   .isThrownBy(()->underTest.validateIncomingRequest(epoch, sessionId));
	}

	
	@Test
	void testValidateIncomingRequest_SuccessGoodSession() throws Exception {
		var epoch = underTest.serverEpoch();
		var sessionId = "sessionId1";
		underTest.validateIncomingRequest(epoch, sessionId);
		
		assertThatNoException().as("No exception should be thrown when validating a request with a good epoch and no session")
							   .isThrownBy(()->underTest.validateIncomingRequest(epoch, sessionId));
	}

	@Test
	void testValidateIncomingRequest_Failure_BadEpoch() {
		var epoch = "wrongEpoch";
		var sessionId = "sessionId1";
		assertThatExceptionOfType(FgServerStateException.class).as("No exception should be thrown when validating a request with a good epoch and no session")
		   													   .isThrownBy(()->underTest.validateIncomingRequest(epoch, sessionId));
	}

	@Test
	void testValidateIncomingRequest_Failure_BadSession() throws Exception {
		var epoch = underTest.serverEpoch();
		var sessionId = "sessionId1";
		underTest.validateIncomingRequest(epoch, sessionId);
		
		assertThatExceptionOfType(FgServerStateException.class).as("No exception should be thrown when validating a request with a good epoch and no session")
															   .isThrownBy(()->underTest.validateIncomingRequest(epoch, "sessionId2"));
	}
}
