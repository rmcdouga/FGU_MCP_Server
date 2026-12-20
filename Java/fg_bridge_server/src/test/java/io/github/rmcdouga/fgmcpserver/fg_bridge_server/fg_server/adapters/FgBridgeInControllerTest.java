package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server.adapters;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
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
	@MockitoBean FgBridgeIn fgBridgeIn;
	private final RestTestClient restTestClient;

	public FgBridgeInControllerTest(@Autowired RestTestClient restTestClient) {
		this.restTestClient = restTestClient;
		super();
	}

	@Test
	void testHello() {
		// Arrange
		String expected = "{\"ok\":true,\"protocol\":2,\"server_epoch\":\"eaf6c28a9adb516b8c234feb\",\"transport_features\":{\"guard\":true,\"diagnostics\":true}}";
		when(fgBridgeIn.hello(anyString(), anyString(), anyString(), anyString()))
			.thenReturn(expected);
		
		// Act
		// token=9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11&session=1797371901-485413&_fgmcp_req=1-1&info=%7B%22ruleset%22%3A%225E%22%2C%22host%22%3Atrue%2C%22version%22%3A%220.4.12%22%2C%22campaign%22%3A%22SimpleTestCampaign%22%7D
		restTestClient.get().uri(UriComponentsBuilder.fromPath("/bridge/hello")
									   .queryParam("token", "9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11")
									   .queryParam("session", "1797371901-485413")
									   .queryParam("_fgmcp_req", "1-1")
									   .queryParam("info", "{\"ruleset\":\"5E\",\"host\":true,\"version\":\"0.4.12\",\"campaign\":\"SimpleTestCampaign\"}")
									   .build()
									   .encode()
									   .toUri()
									   )
							.exchange()
							.expectBody(String.class)
							.isEqualTo(expected);
		
		// Assert
		verify(fgBridgeIn).hello("9cfae89ac504066a9bdc2368970b552acbe7cea66caea5f7f6d0cb5ffa8a9b11", "1797371901-485413", "1-1", "{\"ruleset\":\"5E\",\"host\":true,\"version\":\"0.4.12\",\"campaign\":\"SimpleTestCampaign\"}");		
	}

	@Disabled("Not yet implemented")
	@Test
	void testGuard() {
		fail("Not yet implemented");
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
