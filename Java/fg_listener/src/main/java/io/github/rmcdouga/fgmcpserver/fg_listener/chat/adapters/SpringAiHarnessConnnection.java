package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import java.time.Duration;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springaicommunity.acp.harness.client.AcpHarnessClient;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.AiHarnessConnection;

public class SpringAiHarnessConnnection implements AiHarnessConnection {
	private static final Logger log = LoggerFactory.getLogger(SpringAiHarnessConnnection.class);
	private final AcpHarnessClient harnessClient;

	public SpringAiHarnessConnnection(AcpHarnessClient harnessClient) {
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
