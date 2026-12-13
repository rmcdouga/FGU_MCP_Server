package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;


import io.github.rmcdouga.fgmcpserver.fg_listener.FgListenerApplication;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;

// Comment out the @Disabled annotation below to run this test manually
@Disabled("This test requires a running instance of the Spring AI Harness, which is not available in a CI/CD environment.")
@SpringBootTest(webEnvironment = WebEnvironment.NONE, 
				classes = FgListenerApplication.class,
				properties = { "fglistener.runtime.state.path=springaiharnesschatplannertest.listener.state.json",	// So this test doesn't interfere with the main app's listener.state.json
							   "spring.ai.acp.harness.runtime=github-copilot-cli",
							   "spring.ai.acp.harness.model=ollama-http-127.0.0.1-11434/qwen4:35b-a3b-nvfp4",
							   "logging.level.io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters.SpringAiHarnessConnection=DEBUG",
							 }	
				)
@ActiveProfiles({ "disable-main-app-runner"})
class SpringAiHarnessConnectionIT {
	private static final Path RESOURCES_DIR = Path.of("src", "test", "resources");
	private static final Path PAYLOAD_EXAMPLE_PATH = RESOURCES_DIR.resolve("spring-ai-harness-payload-example.json");
	private static final Path GM_PAYLOAD_EXAMPLE_PATH = RESOURCES_DIR.resolve("spring-ai-harness-payload-example-gm.json");
	
	@Test
	void testSendPrompt(@Autowired SpringAiHarnessConnnection harnessConnnection) throws Exception {
		// Arrange
		String payload = Files.readString(PAYLOAD_EXAMPLE_PATH);
		// Act
		String result = harnessConnnection.sendPrompt(SessionId.fromString("SpringAiHarnessConnectionTest-testSendPrompt-session"), payload);
		
		System.out.println("testSendPrompt response:\n" + result);
		assertThat(result).isNotNull();
		assertThat(result).isNotBlank();
	}
	
	@Test
	void testSendGmPrompt(@Autowired SpringAiHarnessConnnection harnessConnnection) throws Exception {
		// Arrange
		String payload = Files.readString(GM_PAYLOAD_EXAMPLE_PATH);
		// Act
		String result = harnessConnnection.sendPrompt(SessionId.fromString("SpringAiHarnessConnectionTest-testGmSendPrompt-session"), payload);
		
		
		System.out.println("testSendGmPrompt response:\n" + result);
		assertThat(result).isNotNull();
		assertThat(result).isNotBlank();
	}
	
}
