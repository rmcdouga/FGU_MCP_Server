package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.PlannerResponseValidator;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
import org.springaicommunity.acp.harness.client.AcpHarnessClient;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectWriter;
import tools.jackson.databind.json.JsonMapper;

public class SpringAiHarnessChatPlanner implements ChatPlanner {
	private final AcpHarnessClient harnessClient;
	private final String promptTemplate;
	private final ObjectWriter objectWriter;
	private final PlannerResponseValidator responseValidator;

	public SpringAiHarnessChatPlanner(AcpHarnessClient harnessClient, String promptTemplate, JsonMapper jsonMapper) {
		this.harnessClient = harnessClient;
		this.promptTemplate = promptTemplate;
		this.objectWriter = jsonMapper.writer();
		this.responseValidator = new PlannerResponseValidator(jsonMapper);
	}

	@Override
	public PlanningResponse plan(SessionId sessionId, String instructions, PlanningQuery planningQuery) {
		String queryJson = queryAsJson(planningQuery);
		String prompt = promptTemplate.formatted(instructions, queryJson);
	String rawResponse = harnessClient.prompt()
				.session(sessionId.asString())
				.user(prompt)
				.call()
				.content();
		return responseValidator.validate(rawResponse);
	}

	private String queryAsJson(PlanningQuery planningQuery) {
		try {
			return objectWriter.writeValueAsString(planningQuery);
		} catch (JacksonException e) {
			throw new IllegalStateException("Failed to serialize planner request data.", e);
		}
	}

}
