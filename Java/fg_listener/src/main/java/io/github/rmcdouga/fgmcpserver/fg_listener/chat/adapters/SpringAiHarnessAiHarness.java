package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springaicommunity.acp.harness.client.AcpHarnessClient;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.AiHarness;

public class SpringAiHarnessAiHarness implements AiHarness {
	private static final Logger log = LoggerFactory.getLogger(SpringAiHarnessAiHarness.class);
	private final AcpHarnessClient harnessClient;

	public SpringAiHarnessAiHarness(AcpHarnessClient harnessClient) {
		this.harnessClient = harnessClient;
		super();
	}

	@Override
	public String sendPrompt(SessionId sessionId, String prompt) {
		log.debug("Sending prompt to AI harness for session {}:\n{}", sessionId, prompt);
		String response = harnessClient.prompt()
									   .session(sessionId.asString())
									   .user(prompt)
								       .options(o -> o.timeout(Duration.ofMinutes(10)))
									   .call()
									   .content();
		log.debug("Model response:\n{}", response);
		return response;
	}
}
