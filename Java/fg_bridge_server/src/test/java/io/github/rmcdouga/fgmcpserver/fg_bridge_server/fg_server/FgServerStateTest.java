package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.ConfigJson;
import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.FgServerState.FgServerStateException;

@ExtendWith(MockitoExtension.class)
class FgServerStateTest {

	private FgServerState underTest;
	private final ConfigJson configJson;

	public FgServerStateTest(@Mock ConfigJson configJson) {
		this.configJson = configJson;
		this.underTest = new FgServerState(FgExtensionState::new, configJson);
		super();
	}


	@Test
	void testValidateIncomingRequest_SuccessNoSession() {
		// Arrange
		var token = "token";
		var sessionId = "foo";
		when(configJson.token()).thenReturn(token);
		
		// Act & Assert
		assertThatNoException().as("No exception should be thrown when validating a request with a good epoch and no session")
							   .isThrownBy(()->underTest.validateIncomingRequest(token, sessionId));
	}

	
	@Test
	void testValidateIncomingRequest_SuccessGoodSession() throws Exception {
		var token = "token";
		var sessionId = "sessionId1";
		when(configJson.token()).thenReturn(token).thenReturn(token);
		underTest.validateIncomingRequest(token, sessionId);
		
		assertThatNoException().as("No exception should be thrown when validating a request with a good epoch and no session")
							   .isThrownBy(()->underTest.validateIncomingRequest(token, sessionId));
	}

	@Test
	void testValidateIncomingRequest_Failure_BadToken() {
		var token = "wrongtoken";
		var sessionId = "sessionId1";
		when(configJson.token()).thenReturn("token");
		assertThatExceptionOfType(FgServerStateException.class).as("No exception should be thrown when validating a request with a good epoch and no session")
		   													   .isThrownBy(()->underTest.validateIncomingRequest(token, sessionId));
	}

	@Test
	void testValidateIncomingRequest_Failure_BadSession() throws Exception {
		var token = "token";
		var sessionId = "sessionId1";
		when(configJson.token()).thenReturn(token).thenReturn(token);
		underTest.validateIncomingRequest(token, sessionId);
		
		assertThatExceptionOfType(FgServerStateException.class).as("No exception should be thrown when validating a request with a good epoch and no session")
															   .isThrownBy(()->underTest.validateIncomingRequest(token, "sessionId2"));
	}
}
