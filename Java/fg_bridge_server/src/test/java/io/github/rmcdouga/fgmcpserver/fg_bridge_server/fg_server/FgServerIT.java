package io.github.rmcdouga.fgmcpserver.fg_bridge_server.fg_server;

import org.junit.jupiter.api.BeforeEach;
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
							   .queryParam("info", "info")
							   .build())
					.accept(MediaType.APPLICATION_JSON)
					.exchange()
					.expectStatus().isOk()
					.expectBody().jsonPath("$.ok").isEqualTo(true)
								 .jsonPath("$.protocol").isEqualTo(2)
								 .jsonPath("$.server_epoch").isEqualTo(fgServerState.serverEpoch())
								 .jsonPath("$.transport_features.guard").isEqualTo(true)
								 .jsonPath("$.transport_features.diagnostics").isEqualTo(true);
	}

}
