package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FgServerIT {

	@LocalServerPort int port;
	private RestTestClient client;
	
	@BeforeEach
	void setup() {
		 client = RestTestClient.bindToServer()
					.baseUrl("http://localhost:%d/bridge".formatted(port))
					.build();
	}

	@Test
	void testHello(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/hello")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("info", "{}")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true)
								 .jsonPath("$.protocol").isEqualTo(2)
								 .jsonPath("$.server_epoch").isEqualTo(fgServerState.serverEpoch())
								 .jsonPath("$.transport_features.guard").isEqualTo(true)
								 .jsonPath("$.transport_features.diagnostics").isEqualTo(true)
								 ;
	}

	@Test
	void testHello_wrongToken(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/hello")
							   .queryParam("token", "wrongToken")
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("info", "{}")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isUnauthorized()
					.expectBody().jsonPath("$.ok").isEqualTo(false)
								 .jsonPath("$.error").isEqualTo("Invalid pairing token")
								 ;
	}

	@Test
	void testGuard(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/guard")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("ai_after", "0")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true)
								 .jsonPath("$.server_epoch").isEqualTo(fgServerState.serverEpoch())
								 ;
	}

	@Test
	void testGuard_wrongToken(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/guard")
							   .queryParam("token", "wrongToken")
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("ai_after", "0")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isUnauthorized()
					.expectBody().jsonPath("$.ok").isEqualTo(false)
								 .jsonPath("$.error").isEqualTo("Invalid pairing token");
	}

	@Test
	void testGuard_wrongSession(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/guard")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("ai_after", "0")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true);

		client.get().uri(ub->ub.path("/guard")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "different_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("ai_after", "0")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isBadRequest()
					.expectBody().jsonPath("$.ok").isEqualTo(false)
								 .jsonPath("$.error").isEqualTo("Unknown FG session; reconnect with /fgmcp start");
	}

	@Disabled("Not yet implemented")
	@Test
	void testPoll(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/guard")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("epoch", fgServerState.serverEpoch())
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true)
								 .jsonPath("$.server_epoch").isEqualTo(fgServerState.serverEpoch())
								 ;
	}

	@Disabled("Not yet implemented")
	@Test
	void testTick(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/tick")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("ai_after", "0")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true)
								 .jsonPath("$.server_epoch").isEqualTo(fgServerState.serverEpoch())
								 .jsonPath("$.ai_status").isEmpty()
								 .jsonPath("$.ai_cursor").isEqualTo(0)
								 .jsonPath("$.queue_pending").isEqualTo(0)
								 ;
	}

	@Disabled("Not yet implemented")
	@Test
	void testUpload(@Autowired FgServerState fgServerState) {
		client.get().uri(ub->ub.path("/upload")
							   .queryParam("token", fgServerState.token())
							   .queryParam("session", "FgServerIT_session")
							   .queryParam("_fgmcp_req", "FgServerIT_fgmcp_req")
							   .queryParam("ai_after", "0")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true)
								 .jsonPath("$.server_epoch").isEqualTo(fgServerState.serverEpoch())
								 ;
	}

}
