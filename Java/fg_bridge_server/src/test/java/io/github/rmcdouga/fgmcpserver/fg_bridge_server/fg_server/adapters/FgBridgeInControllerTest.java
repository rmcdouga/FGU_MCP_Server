package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.ports.FgBridgeIn;

@WebMvcTest(FgBridgeInController.class)
@AutoConfigureRestTestClient
class FgBridgeInControllerTest {
	private static final String PARAM_NAME_EPOCH = "epoch";

	private static final String PARAM_NAME_AI_AFTER = "ai_after";

	private static final Logger log = LoggerFactory.getLogger(FgBridgeInControllerTest.class);

	private static final String PARAM_NAME_TOKEN = "token";
	private static final String PARAM_NAME_SESSION = "session";
	private static final String PARAM_NAME_FGMCP_REQ = "_fgmcp_req";
	private static final String PARAM_NAME_INFO = "info";
	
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

		String expected = "{\"ok\":true,\"protocol\":2,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\",\"transport_features\":{\"guard\":true,\"diagnostics\":true}}";
		when(fgBridgeIn.hello(anyString(), anyString(), anyString(), anyString()))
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
							.exchange()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).hello(param_value_token, param_value_session, param_value_fgmcp_req, param_value_info);		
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
							.exchange()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).guard(param_value_token, param_value_session, param_value_fgmcp_req, param_value_ai_after);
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
							.exchange()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).poll(param_value_token, param_value_session, param_value_fgmcp_req, param_value_epoch);
	}

	@Test
	void testTick() {
		// Arrange
		String param_value_token = "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11";
		String param_value_session = "1797371901-485413";
		String param_value_fgmcp_req = "1-1";
		String param_value_ai_after = "0";

		String expected = "{\"ok\":true,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\"}";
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
							.exchange()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).tick(param_value_token, param_value_session, param_value_fgmcp_req, param_value_ai_after);
	}

	@Disabled("Not yet implemented")
	@Test
	void testUpload() {
		fail("Not yet implemented");
	}
}
