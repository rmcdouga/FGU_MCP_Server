package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.assertj.core.api.Assertions.assertThatNoException;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.ConfigJson;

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
		assertThatExceptionOfType(FgServerState.InvalidTokenException.class).as("No exception should be thrown when validating a request with a good epoch and no session")
		   													   .isThrownBy(()->underTest.validateIncomingRequest(token, sessionId));
	}

	@Test
	void testValidateIncomingRequest_Failure_BadSession() throws Exception {
		var token = "token";
		var sessionId = "sessionId1";
		when(configJson.token()).thenReturn(token).thenReturn(token);
		underTest.validateIncomingRequest(token, sessionId);
		
		assertThatExceptionOfType(FgServerState.InvalidSessionException.class).as("No exception should be thrown when validating a request with a good epoch and no session")
															   .isThrownBy(()->underTest.validateIncomingRequest(token, "sessionId2"));
	}

	@Test
	void testValidateIncomingHelloRequest_AllowsSessionChange() {
		when(configJson.token()).thenReturn("token");

		assertThatNoException().isThrownBy(() -> underTest.validateIncomingHelloRequest("token", "session-1"));
		assertThatNoException().isThrownBy(() -> underTest.validateIncomingHelloRequest("token", "session-2"));
	}

	@ParameterizedTest
	@org.junit.jupiter.params.provider.ValueSource(strings = {"", "contains space", "slash/name", "bad!"})
	void testValidateIncomingHelloRequest_RejectsInvalidSessionFormat(String sessionId) {
		when(configJson.token()).thenReturn("token");

		assertThatExceptionOfType(FgServerState.InvalidSessionException.class)
				.isThrownBy(() -> underTest.validateIncomingHelloRequest("token", sessionId));
	}
}
