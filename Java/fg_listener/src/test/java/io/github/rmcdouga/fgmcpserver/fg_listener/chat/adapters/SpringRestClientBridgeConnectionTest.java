package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import static org.assertj.core.api.Assertions.assertThat;
import static com.github.tomakehurst.wiremock.client.WireMock.*;

import java.time.Duration;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.client.RestClient;
import org.wiremock.spring.ConfigureWireMock;
import org.wiremock.spring.EnableWireMock;

import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.http.ResponseDefinition;
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo;
import com.github.tomakehurst.wiremock.junit5.WireMockTest;
import com.github.tomakehurst.wiremock.recording.SnapshotRecordResult;
import com.github.tomakehurst.wiremock.stubbing.StubMapping;

import io.github.rmcdouga.fgmcpserver.fg_listener.ConfigJson;
import io.github.rmcdouga.fgmcpserver.fg_listener.FgListenerApplication;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge.BridgeServerTest;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.BridgeConnection;

@WireMockTest()
@SpringBootTest(webEnvironment = WebEnvironment.NONE, 
				classes = FgListenerApplication.class,
				// Wiremock produces a lot of output, the following entries reduce that output.  They can be removed for debugging.
				properties = {"org.wiremock.spring=WARN", 
							  "logging.level.WireMock.wiremock=WARN",
							  "fglistener.runtime.state.path=restclientretrievertest.listener.state.json",	// So this test doesn't interfere with the main app's listener.state.json
							 }

				)
@EnableWireMock(@ConfigureWireMock(
		portProperties = "fglistener.bridge.port"
		)
	)
@ActiveProfiles({ "disable-main-app-runner"})
class SpringRestClientBridgeConnectionTest {
	private static final String ACTUAL_SERVER_URL = "http://127.0.0.1:18765/";

	private static final boolean WIREMOCK_RECORDING = false;
	private static final AdapterMockData mockAdapterData = new AdapterMockData("45e913d2e607dad3da96e4f2", "1794602634-294694");

	private final BridgeConnection underTest;
	private final String token;

	public SpringRestClientBridgeConnectionTest(@Autowired RestClient.Builder restClientBuilder, 
									   @Value("${wiremock.server.baseUrl}") String wireMockUrl,
									   @Autowired ConfigJson configJson
									   ) {
		this.token = configJson.token();
		this.underTest = new SpringRestClientBridgeConnection(restClientBuilder, /* ACTUAL_SERVER_URL */ wireMockUrl, configJson.token());
		super();
	}

	@BeforeEach
	void setUp(WireMockRuntimeInfo wmRuntimeInfo) throws Exception {
		if (WIREMOCK_RECORDING) {
			WireMock.startRecording(ACTUAL_SERVER_URL);
		}
	}

	@AfterEach
	void tearDown() throws Exception {
		if (WIREMOCK_RECORDING) {
			SnapshotRecordResult recordings = WireMock.stopRecording();
			List<StubMapping> mappings = recordings.getStubMappings();
			System.out.println("Found " + mappings.size() + " recordings.");
			for (StubMapping mapping : mappings) {
				ResponseDefinition response = mapping.getResponse();
				var jsonBody = response.getJsonBody();
				System.out.println(jsonBody == null ? "JsonBody is null" : jsonBody.toPrettyString());
			}
		}
	}
	
	@Test
	void testBridgeStatus_Success() {
		String expected = mockAdapterData.bridge().serverStatusResponseSuccess();
		// Arrange
		stubFor(WireMock.get(WireMock.urlEqualTo("/api/status"))
				.willReturn(WireMock.aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody(expected)));
		// Act
		String status = underTest.bridgeStatus().orElseThrow();

		// Assert
		assertThat(status).isEqualTo(expected);

		verify(getRequestedFor(urlEqualTo("/api/status"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token)))
				;	
	}

	@Test
	void testBridgeStatus_Failure() {
		// Arrange
		String expected = mockAdapterData.bridge().serverStatusResponseFail();
		stubFor(WireMock.get(WireMock.urlEqualTo("/api/status"))
				.willReturn(WireMock.aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody(expected)));

		// Act
		var status = underTest.bridgeStatus().orElseThrow();

		// Assert
		assertThat(status).isEqualTo(expected);
		
		verify(getRequestedFor(urlEqualTo("/api/status"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token)))
				;	
	}

	@Test
	void testBridgeStatus_InvalidJson() {
		// Arrange
		String expected = "{ foo: }";
		stubFor(WireMock.get(WireMock.urlEqualTo("/api/status"))
				.willReturn(WireMock.aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody(expected)));

		// Act
		var status = underTest.bridgeStatus().orElseThrow();

		// Assert
		assertThat(status).isEqualTo(expected);
		
		verify(getRequestedFor(urlEqualTo("/api/status"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token)))
				;	
	}

	@Test
	void testBridgeStatus_Unauthorized() {
		// Arrange
		// return unauthorized response
		stubFor(WireMock.get(WireMock.urlEqualTo("/api/status"))
				.willReturn(WireMock.aResponse()
						.withStatus(401)
						.withHeader("Content-Type", "application/json")
						.withBody("{\"ok\":false,\"error\":\"Unauthorized\"}")));

		// Act
		var status = underTest.bridgeStatus();

		// Assert
		assertThat(status).isEmpty();
		
		verify(getRequestedFor(urlEqualTo("/api/status"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token)))
				;	
	}
	
	@Test
	void testPollForChatEvents_Success_NoEntries() {
		// Arrange
		String expected = mockAdapterData.bridge().chatEventsResponseSuccessNoEntries();
		stubFor(WireMock.get(WireMock.urlPathEqualTo("/api/chat/queries"))
				.withQueryParam("after", WireMock.equalTo("0"))
				.withQueryParam("limit", WireMock.equalTo("50"))
				.withQueryParam("wait", WireMock.equalTo("5"))
				.willReturn(WireMock.aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody(expected)));

		// Act
		var events = underTest.pollForChatEvents(0, Duration.ofSeconds(5)).orElseThrow();

		// Assert
		assertThat(events).isEqualTo(expected);
		
		verify(getRequestedFor(urlPathEqualTo("/api/chat/queries"))
				.withQueryParam("after", WireMock.equalTo("0"))
				.withQueryParam("limit", WireMock.equalTo("50"))
				.withQueryParam("wait", WireMock.equalTo("5"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token)))
				;
	}

	@Test
	void testPollForChatEvents_Success_WithEntries() {
		// Arrange
		String expected = mockAdapterData.bridge().chatEventsResponseSuccessWithEntries();
		stubFor(WireMock.get(WireMock.urlPathEqualTo("/api/chat/queries"))
				.withQueryParam("after", WireMock.equalTo("0"))
				.withQueryParam("limit", WireMock.equalTo("50"))
				.withQueryParam("wait", WireMock.equalTo("5"))
				.willReturn(WireMock.aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody(expected)));

		// Act
		var events = underTest.pollForChatEvents(0, Duration.ofSeconds(5)).orElseThrow();
		
		// Assert
		assertThat(events).isEqualTo(expected);

		verify(getRequestedFor(urlPathEqualTo("/api/chat/queries"))
				.withQueryParam("after", WireMock.equalTo("0"))
				.withQueryParam("limit", WireMock.equalTo("50"))
				.withQueryParam("wait", WireMock.equalTo("5"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token)))
				;
	}
	
	@Test
	void testBridgeCommand_Success() {
		// Arrange
		String expectedRequest = BridgeServerTest.COMMAND_CHAT_REPLY_REQUEST;
		String expectedResponse = BridgeServerTest.COMMAND_CHAT_REPLY_RESPONSE;
		stubFor(WireMock.post(WireMock.urlEqualTo("/api/command"))
				.willReturn(WireMock.aResponse()
						.withHeader("Content-Type", "application/json")
						.withBody(expectedResponse)));
		// Act
		var status = underTest.bridgeCommand(expectedRequest)
							   .orElseThrow();

		// Assert
		assertThat(status).isEqualTo(expectedResponse);
		
		verify(postRequestedFor(urlEqualTo("/api/command"))
				.withHeader("Authorization", WireMock.equalTo("Bearer " + token))
				.withRequestBody(equalToJson(expectedRequest, true, true)))
				;	
	}
}
