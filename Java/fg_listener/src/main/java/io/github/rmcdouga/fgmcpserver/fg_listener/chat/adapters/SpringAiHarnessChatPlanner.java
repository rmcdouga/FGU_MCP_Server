package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.PlannerResponseValidator;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatRetriever;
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
	public PlanningResponse plan(ChatRetriever.QueryBatch.QueryEntry queryEntry) {
		String queryJson = queryAsJson(queryEntry.request());
		String prompt = promptTemplate.formatted(queryEntry.instructions(), queryJson);
		String rawResponse = harnessClient.prompt()
				.session(queryEntry.request().queryId().sessionId().asString())
				.user(prompt)
				.call()
				.content();
		return responseValidator.validate(rawResponse);
	}

	private String queryAsJson(ChatRetriever.QueryBatch.ChatRequest request) {
		try {
			return objectWriter.writeValueAsString(new QueryData(
					request.queryId().asString(),
					request.question(),
					request.sender(),
					request.requesterRole(),
					request.replyVisibility(),
					request.character(),
					request.campaign(),
					request.ruleset()));
		} catch (JacksonException e) {
			throw new IllegalStateException("Failed to serialize planner request data.", e);
		}
	}

	private record QueryData(
			String query_id,
			String question,
			String sender,
			String requester_role,
			String reply_visibility,
			String character,
			String campaign,
			String ruleset
	) {
	}
}
