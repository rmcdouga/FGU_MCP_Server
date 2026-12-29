package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters;

import static org.mockito.Mockito.*;

import java.util.function.UnaryOperator;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;
import org.springframework.web.util.UriComponents;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

@WebMvcTest(FgBridgeInController.class)
@AutoConfigureRestTestClient
@Import(BridgeLoopbackBoundaryFilter.class)
class FgBridgeInControllerTest {
	private static final Logger log = LoggerFactory.getLogger(FgBridgeInControllerTest.class);
	private static final String LOOPBACK_HOST_HEADER = "127.0.0.1:80";
	private static final String LOOPBACK_REJECT_JSON = "{\"ok\": false, \"error\": \"Only direct loopback clients are accepted\"}";

	private static final String PARAM_NAME_TOKEN = "token";
	private static final String PARAM_NAME_SESSION = "session";
	private static final String PARAM_NAME_FGMCP_REQ = "_fgmcp_req";
	private static final String PARAM_NAME_INFO = "info";
	private static final String PARAM_NAME_AI_AFTER = "ai_after";
	private static final String PARAM_NAME_EPOCH = "epoch";
	private static final String PARAM_NAME_TOTAL = "total";
	private static final String PARAM_NAME_TRANSFER = "transfer";
	private static final String PARAM_NAME_UPLOAD = "upload";
	private static final String PARAM_NAME_DATA = "data";
	private static final String PARAM_NAME_INDEX = "index";
	
	@MockitoBean FgBridgeIn fgBridgeIn;
	private final RestTestClient restTestClient;

	public FgBridgeInControllerTest(@Autowired RestTestClient restTestClient) {
		this.restTestClient = restTestClient;
		super();
	}

	@Test
	void testHello() {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_info = "{\"ruleset\":\"5E\",\"host\":true,\"version\":\"0.4.12\",\"campaign\":\"SimpleTestCampaign\"}";
		IO.println(param_value_info);
		String expected = "{\"ok\":true,\"protocol\":2,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\",\"transport_features\":{\"guard\":true,\"diagnostics\":true}}";
		when(fgBridgeIn.hello(anyString(), anyString(), anyString(), anyString(), isNull()))
			.thenReturn(expected);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-1&info=%7B%22ruleset%22%3A%225E%22%2C%22host%22%3Atrue%2C%22version%22%3A%220.4.12%22%2C%22campaign%22%3A%22SimpleTestCampaign%22%7D
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .queryParam(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParam(PARAM_NAME_INFO, param_value_info)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isOk()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).hello(param_value_token, param_value_session, param_value_fgmcp_req, param_value_info, null);
	}

	@Test
	void testHello_rejectsNonLoopbackHost() {
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
								   .queryParam(PARAM_NAME_TOKEN, "valid-token")
								   .queryParam(PARAM_NAME_SESSION, "1797371901-485413")
								   .queryParam(PARAM_NAME_FGMCP_REQ, "1-1")
								   .queryParam(PARAM_NAME_INFO, "{}")
								   .build()
								   .encode()
								   .toUri())
							.header("Host", "localhost:80")
							.exchange()
							.expectStatus().isForbidden()
							.expectBody(String.class)
							.isEqualTo(LOOPBACK_REJECT_JSON);

		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testHello_rejectsOriginHeader() {
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
								   .queryParam(PARAM_NAME_TOKEN, "valid-token")
								   .queryParam(PARAM_NAME_SESSION, "1797371901-485413")
								   .queryParam(PARAM_NAME_FGMCP_REQ, "1-1")
								   .queryParam(PARAM_NAME_INFO, "{}")
								   .build()
								   .encode()
								   .toUri())
							.header("Host", LOOPBACK_HOST_HEADER)
							.header("Origin", "http://127.0.0.1:80")
							.exchange()
							.expectStatus().isForbidden()
							.expectBody(String.class)
							.isEqualTo(LOOPBACK_REJECT_JSON);

		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testHello_boundaryFailurePrecedesTokenValidation() {
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
								   .queryParam(PARAM_NAME_TOKEN, "invalid-token")
								   .queryParam(PARAM_NAME_SESSION, "1797371901-485413")
								   .queryParam(PARAM_NAME_FGMCP_REQ, "1-1")
								   .queryParam(PARAM_NAME_INFO, "{}")
								   .build()
								   .encode()
								   .toUri())
							.header("Host", "localhost:80")
							.exchange()
							.expectStatus().isForbidden()
							.expectBody(String.class)
							.isEqualTo(LOOPBACK_REJECT_JSON);

		verifyNoInteractions(fgBridgeIn);
	}

	@ParameterizedTest
	@ValueSource(strings = {"token", "session"})
	void testHello_missingParameter(String missingParamName) {
		// Arrange
		MissingParameterBuilder missingParamBuilder = new MissingParameterBuilder(missingParamName);
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_info = "{\"ruleset\":\"5E\",\"host\":true,\"version\":\"0.4.12\",\"campaign\":\"SimpleTestCampaign\"}";
		String expectedMsg = "%s parameter was not provided in %s request".formatted(missingParamName, "hello");
		String expectedJson = "{\"ok\": false, \"error\": \"%s\"}".formatted(expectedMsg);
		when(fgBridgeIn.hello(anyString(), anyString(), anyString(), anyString(), isNull()))
					   .thenReturn(expectedJson);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-1&info=%7B%22ruleset%22%3A%225E%22%2C%22host%22%3Atrue%2C%22version%22%3A%220.4.12%22%2C%22campaign%22%3A%22SimpleTestCampaign%22%7D
		var responseSpec = restTestClient.get().uri(missingParamBuilder.fromPath("/bridge/hello")
									   .queryParamIfNotMissing(PARAM_NAME_TOKEN, param_value_token)
									   .queryParamIfNotMissing(PARAM_NAME_SESSION, param_value_session)
									   .queryParamIfNotMissing(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParamIfNotMissing(PARAM_NAME_INFO, param_value_info)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange();
		
		switch(missingParamName) {
			case "token" -> responseSpec.expectStatus().isUnauthorized();
			case "session" -> responseSpec.expectStatus().isBadRequest();
			default -> throw new IllegalArgumentException("Unexpected value: " + missingParamName);
		}
		responseSpec.expectBody(String.class).isEqualTo(expectedJson);

		// Assert
		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testHello_missingOptionalParameters() {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String expected = "{\"ok\":true,\"protocol\":2,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\",\"transport_features\":{\"guard\":true,\"diagnostics\":true}}";
		when(fgBridgeIn.hello(anyString(), anyString(), isNull(), eq("{}"), isNull()))
			.thenReturn(expected);

		// Act
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .build()
									   .encode()
									   .toUri())
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isOk()
							.expectBody(String.class)
							.isEqualTo(expected);

		// Assert
		verify(fgBridgeIn).hello(param_value_token, param_value_session, null, "{}", null);
	}

	@ParameterizedTest
	@ValueSource(strings = {"not-json", "[]", "\"text\"", "true", "1", "null"})
	void testHello_invalidInfoJsonObject(String invalidInfo) {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String expected = "{\"ok\": false, \"error\": \"info parameter must be a valid JSON object\"}";

		// Act
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .queryParam(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParam(PARAM_NAME_INFO, invalidInfo)
									   .build()
									   .encode()
									   .toUri())
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isBadRequest()
							.expectBody(String.class)
							.isEqualTo(expected);

		// Assert
		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testGuard() {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_ai_after = "0";

		String expected = "{\"ok\":true,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\"}";
		when(fgBridgeIn.guard(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expected);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-15&ai_after=0
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/guard")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .queryParam(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParam(PARAM_NAME_AI_AFTER, param_value_ai_after)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isOk()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).guard(param_value_token, param_value_session, param_value_fgmcp_req, param_value_ai_after);
	}

	@Test
	void testGuard_rejectsNonLoopbackHost() {
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/guard")
								   .queryParam(PARAM_NAME_TOKEN, "valid-token")
								   .queryParam(PARAM_NAME_SESSION, "1797371901-485413")
								   .queryParam(PARAM_NAME_FGMCP_REQ, "1-1")
								   .queryParam(PARAM_NAME_AI_AFTER, "0")
								   .build()
								   .encode()
								   .toUri())
							.header("Host", "localhost:80")
							.exchange()
							.expectStatus().isForbidden()
							.expectBody(String.class)
							.isEqualTo(LOOPBACK_REJECT_JSON);

		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testGuard_rejectsOriginHeader() {
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/guard")
								   .queryParam(PARAM_NAME_TOKEN, "valid-token")
								   .queryParam(PARAM_NAME_SESSION, "1797371901-485413")
								   .queryParam(PARAM_NAME_FGMCP_REQ, "1-1")
								   .queryParam(PARAM_NAME_AI_AFTER, "0")
								   .build()
								   .encode()
								   .toUri())
							.header("Host", LOOPBACK_HOST_HEADER)
							.header("Origin", "http://127.0.0.1:80")
							.exchange()
							.expectStatus().isForbidden()
							.expectBody(String.class)
							.isEqualTo(LOOPBACK_REJECT_JSON);

		verifyNoInteractions(fgBridgeIn);
	}

	@ParameterizedTest
	@ValueSource(strings = {"token", "session", "_fgmcp_req", "ai_after"})
	void testGuard_missingParameter(String missingParamName) {
		// Arrange
		MissingParameterBuilder missingParamBuilder = new MissingParameterBuilder(missingParamName);
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_ai_after = "0";

		String expectedJson = "{\"ok\": false, \"error\": \"%s parameter was not provided in guard request\"}".formatted(missingParamName);
		when(fgBridgeIn.guard(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expectedJson);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-15&ai_after=0
		ResponseSpec responseSpec = restTestClient.get().uri(missingParamBuilder.fromPath("/bridge/guard")
									   .queryParamIfNotMissing(PARAM_NAME_TOKEN, param_value_token)
									   .queryParamIfNotMissing(PARAM_NAME_SESSION, param_value_session)
									   .queryParamIfNotMissing(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParamIfNotMissing(PARAM_NAME_AI_AFTER, param_value_ai_after)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange();
		switch(missingParamName) {
			case "token" -> responseSpec.expectStatus().isUnauthorized();
			case "session",
				 "_fgmcp_req", 
				 "ai_after" -> responseSpec.expectStatus().isBadRequest();
			default -> throw new IllegalArgumentException("Unexpected value: " + missingParamName);
		}
		responseSpec.expectBody(String.class).isEqualTo(expectedJson);
		
		// Assert
		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testPoll() {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_epoch = "eaf6c28a9adb516b8c234feb";
		
		String expected = "{\"ok\":true,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\"}";
		when(fgBridgeIn.poll(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expected);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-9&epoch=eaf6c28a9adb516b8c234feb
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/poll")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .queryParam(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParam(PARAM_NAME_EPOCH, param_value_epoch)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isOk()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).poll(param_value_token, param_value_session, param_value_fgmcp_req, param_value_epoch);
	}

	@Test
	void testPoll_boundaryFailurePrecedesPollValidation() {
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/poll")
								   .queryParam(PARAM_NAME_TOKEN, "valid-token")
								   .queryParam(PARAM_NAME_SESSION, "1797371901-485413")
								   .queryParam(PARAM_NAME_FGMCP_REQ, "1-1")
								   .build()
								   .encode()
								   .toUri())
							.header("Host", "localhost:80")
							.exchange()
							.expectStatus().isForbidden()
							.expectBody(String.class)
							.isEqualTo(LOOPBACK_REJECT_JSON);

		verifyNoInteractions(fgBridgeIn);
	}

	@ParameterizedTest
	@ValueSource(strings = {"token", "session", "_fgmcp_req", "epoch"})
	void testPoll_missingParameter(String missingParamName) {
		// Arrange
		MissingParameterBuilder missingParamBuilder = new MissingParameterBuilder(missingParamName);
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_epoch = "eaf6c28a9adb516b8c234feb";
		
		String expectedJson = "{\"ok\": false, \"error\": \"%s parameter was not provided in poll request\"}".formatted(missingParamName);
		when(fgBridgeIn.poll(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expectedJson);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-9&epoch=eaf6c28a9adb516b8c234feb
		ResponseSpec responseSpec = restTestClient.get().uri(missingParamBuilder.fromPath("/bridge/poll")
									   .queryParamIfNotMissing(PARAM_NAME_TOKEN, param_value_token)
									   .queryParamIfNotMissing(PARAM_NAME_SESSION, param_value_session)
									   .queryParamIfNotMissing(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParamIfNotMissing(PARAM_NAME_EPOCH, param_value_epoch)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange();
		switch(missingParamName) {
			case "token" -> responseSpec.expectStatus().isUnauthorized();
			case "session",
				 "_fgmcp_req", 
				 "epoch" -> responseSpec.expectStatus().isBadRequest();
			default -> throw new IllegalArgumentException("Unexpected value: " + missingParamName);
		}
		responseSpec.expectBody(String.class).isEqualTo(expectedJson);
		
		// Assert
		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testTick() {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_ai_after = "0";

		String expected = "{\"ok\":true,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\",\"ai_status\":[],\"ai_cursor\":0,\"queue_pending\":0}";
		when(fgBridgeIn.tick(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expected);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-22&ai_after=0
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/tick")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .queryParam(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParam(PARAM_NAME_AI_AFTER, param_value_ai_after)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isOk()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).tick(param_value_token, param_value_session, param_value_fgmcp_req, param_value_ai_after);
	}

	@ParameterizedTest
	@ValueSource(strings = {"token", "session", "_fgmcp_req", "ai_after"})
	void testTick_missingParameter(String missingParamName) {
		// Arrange
		MissingParameterBuilder missingParamBuilder = new MissingParameterBuilder(missingParamName);
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_ai_after = "0";

		String expectedJson = "{\"ok\": false, \"error\": \"%s parameter was not provided in tick request\"}".formatted(missingParamName);
		when(fgBridgeIn.tick(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expectedJson);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-22&ai_after=0
		ResponseSpec responseSpec = restTestClient.get().uri(missingParamBuilder.fromPath("/bridge/tick")
									   .queryParamIfNotMissing(PARAM_NAME_TOKEN, param_value_token)
									   .queryParamIfNotMissing(PARAM_NAME_SESSION, param_value_session)
									   .queryParamIfNotMissing(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParamIfNotMissing(PARAM_NAME_AI_AFTER, param_value_ai_after)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange();
		switch(missingParamName) {
			case "token" -> responseSpec.expectStatus().isUnauthorized();
			case "session",
				 "_fgmcp_req", 
				 "ai_after" -> responseSpec.expectStatus().isBadRequest();
			default -> throw new IllegalArgumentException("Unexpected value: " + missingParamName);
		}
		responseSpec.expectBody(String.class).isEqualTo(expectedJson);
		
		// Assert
		verifyNoInteractions(fgBridgeIn);
	}

	@Test
	void testUpload() {
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-4&total=1&transfer=1797371901-485413-u1&upload=1797371901-485413-u1-s640
		// &data=7b226576656e7473223a5b7b2273656e646572223a22222c2274696d65223a313739373337313930352c227669736962696c697479223a227075626c6963222c226964223a22313739373337313930312d3438353431333a636861743a31222c2274657874223a225b4647204d43505d20436f6e6e656374656420746f20746865206c6f63616c204d4350207365727665722e2052656164732072756e206469726563746c793b207772697465732f64656c65746573207573652072656d656d6265726564205965732f4e6f207065726d697373696f6e206469616c6f67732e222c226576656e74223a22636861745f6c696e65222c22726f6c65223a22706c61796572227d5d2c226b696e64223a226576656e7473227d
		// &index=1
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_total = "1";
		String param_value_transfer = "1797371901-485413-u1";
		String param_value_upload = "1797371901-485413-u1-s640";
		String param_value_data = "7b226576656e7473223a5b7b2273656e646572223a22222c2274696d65223a313739373337313930352c227669736962696c697479223a227075626c6963222c226964223a22313739373337313930312d3438353431333a636861743a31222c2274657874223a225b4647204d43505d20436f6e6e656374656420746f20746865206c6f63616c204d4350207365727665722e2052656164732072756e206469726563746c793b207772697465732f64656c65746573207573652072656d656d6265726564205965732f4e6f207065726d697373696f6e206469616c6f67732e222c226576656e74223a22636861745f6c696e65222c22726f6c65223a22706c61796572227d5d2c226b696e64223a226576656e7473227d";
		String param_value_index = "1";

		String expected = "{\"ok\":true,\"complete\":true}";
		when(fgBridgeIn.upload(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expected);
		
		// Act
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/upload")
									   .queryParam(PARAM_NAME_TOKEN, param_value_token)
									   .queryParam(PARAM_NAME_SESSION, param_value_session)
									   .queryParam(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParam(PARAM_NAME_TOTAL, param_value_total)
									   .queryParam(PARAM_NAME_TRANSFER, param_value_transfer)
									   .queryParam(PARAM_NAME_UPLOAD, param_value_upload)
									   .queryParam(PARAM_NAME_DATA, param_value_data)
									   .queryParam(PARAM_NAME_INDEX, param_value_index)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange()
							.expectStatus().isOk()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).upload(param_value_token, 
								  param_value_session, 
								  param_value_fgmcp_req, 
								  param_value_total, 
								  param_value_transfer, 
								  param_value_upload, 
								  param_value_data, 
								  param_value_index);
	}
	
	@ParameterizedTest
	@ValueSource(strings = {"token", "session", "_fgmcp_req", "total", "transfer", "upload", "data", "index"})
	void testUpload_missingParamter(String missingParamName) {
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-4&total=1&transfer=1797371901-485413-u1&upload=1797371901-485413-u1-s640
		// &data=7b226576656e7473223a5b7b2273656e646572223a22222c2274696d65223a313739373337313930352c227669736962696c697479223a227075626c6963222c226964223a22313739373337313930312d3438353431333a636861743a31222c2274657874223a225b4647204d43505d20436f6e6e656374656420746f20746865206c6f63616c204d4350207365727665722e2052656164732072756e206469726563746c793b207772697465732f64656c65746573207573652072656d656d6265726564205965732f4e6f207065726d697373696f6e206469616c6f67732e222c226576656e74223a22636861745f6c696e65222c22726f6c65223a22706c61796572227d5d2c226b696e64223a226576656e7473227d
		// &index=1
		// Arrange
		MissingParameterBuilder missingParamBuilder = new MissingParameterBuilder(missingParamName);
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_total = "1";
		String param_value_transfer = "1797371901-485413-u1";
		String param_value_upload = "1797371901-485413-u1-s640";
		String param_value_data = "7b226576656e7473223a5b7b2273656e646572223a22222c2274696d65223a313739373337313930352c227669736962696c697479223a227075626c6963222c226964223a22313739373337313930312d3438353431333a636861743a31222c2274657874223a225b4647204d43505d20436f6e6e656374656420746f20746865206c6f63616c204d4350207365727665722e2052656164732072756e206469726563746c793b207772697465732f64656c65746573207573652072656d656d6265726564205965732f4e6f207065726d697373696f6e206469616c6f67732e222c226576656e74223a22636861745f6c696e65222c22726f6c65223a22706c61796572227d5d2c226b696e64223a226576656e7473227d";
		String param_value_index = "1";

		String expectedJson = "{\"ok\": false, \"error\": \"%s parameter was not provided in upload request\"}".formatted(missingParamName);
		when(fgBridgeIn.upload(anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expectedJson);
		
		// Act
		ResponseSpec responseSpec = restTestClient.get().uri(missingParamBuilder.fromPath("/bridge/upload")
									   .queryParamIfNotMissing(PARAM_NAME_TOKEN, param_value_token)
									   .queryParamIfNotMissing(PARAM_NAME_SESSION, param_value_session)
									   .queryParamIfNotMissing(PARAM_NAME_FGMCP_REQ, param_value_fgmcp_req)
									   .queryParamIfNotMissing(PARAM_NAME_TOTAL, param_value_total)
									   .queryParamIfNotMissing(PARAM_NAME_TRANSFER, param_value_transfer)
									   .queryParamIfNotMissing(PARAM_NAME_UPLOAD, param_value_upload)
									   .queryParamIfNotMissing(PARAM_NAME_DATA, param_value_data)
									   .queryParamIfNotMissing(PARAM_NAME_INDEX, param_value_index)
									   .build()
									   .encode()
									   .toUri()
									   )
							.header("Host", LOOPBACK_HOST_HEADER)
							.exchange();
		switch(missingParamName) {
			case "token" -> responseSpec.expectStatus().isUnauthorized();
			case "session",
				 "_fgmcp_req", 
				 "total", 
				 "transfer", 
				 "upload", 
				 "data", 
				 "index" -> responseSpec.expectStatus().isBadRequest();
			default -> throw new IllegalArgumentException("Unexpected value: " + missingParamName);
		}
		responseSpec.expectBody(String.class).isEqualTo(expectedJson);
		
		// Assert
		verifyNoInteractions(fgBridgeIn);
	}
	
	private static class MissingParameterBuilder {
		private final String missingParamName;

		private MissingParameterBuilder(String missingParamName) {
			this.missingParamName = missingParamName;
		}
		
		MissingParameterUrlComponentBuilder fromPath(String path) {
			return new MissingParameterUrlComponentBuilder(UriComponentsBuilder.fromPath(path));
		}

		private class MissingParameterUrlComponentBuilder {
			private final UriComponentsBuilder builder;

			private MissingParameterUrlComponentBuilder(UriComponentsBuilder builder) {
				this.builder = builder;
			}

			public MissingParameterUrlComponentBuilder queryParamIfNotMissing(String paramName, String paramValue) {
				return applyIf(this, !paramName.equals(missingParamName), b -> {b.builder.queryParam(paramName, paramValue); return b;});
			}

			public UriComponents build() {
				return builder.build();
			}
			
		}
	}
	
	public static <T> T applyIf(T target, boolean condition, UnaryOperator<T> action) {
        return condition ? action.apply(target) : target;
    }
}
