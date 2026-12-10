//package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;
//
//import io.github.rmcdouga.fgmcpserver.fg_listener.chat.PlannerResponseValidator;
//import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
//import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//import org.springaicommunity.acp.harness.client.AcpHarnessClient;
//import tools.jackson.core.JacksonException;
//import tools.jackson.databind.json.JsonMapper;
//
//public class SpringAiHarnessChatPlanner implements ChatPlanner {
//	private static final Logger log = LoggerFactory.getLogger(SpringAiHarnessChatPlanner.class);
//	private final AcpHarnessClient harnessClient;
//	private final String promptTemplate;
//	private final JsonMapper jsonMapper;
//	private final PlannerResponseValidator responseValidator;
//
//	public SpringAiHarnessChatPlanner(AcpHarnessClient harnessClient, String promptTemplate, JsonMapper jsonMapper) {
//		this.harnessClient = harnessClient;
//		this.promptTemplate = promptTemplate;
//		this.jsonMapper = jsonMapper;
//		this.responseValidator = new PlannerResponseValidator(jsonMapper);
//	}
//
//	@Override
//	public PlanningResponse plan(SessionId sessionId, String instructions, PlanningQuery planningQuery) {
//		String queryJson = queryAsJson(planningQuery);
//		String prompt = promptTemplate.formatted(instructions, queryJson);
//		String response = harnessClient.prompt()
//									   .session(sessionId.asString())
//									   .user(prompt)
//									   .call()
//									   .content();
//		log.debug("Model response:\n{}", response);
//		return new PlanningResponse(response, true, true, "{}", null);	// TODO: Validate the response and extract spoilerFree, hostOnly, changesJson, and notesJson
//	}
//
//	private String queryAsJson(PlanningQuery planningQuery) {
//		try {
//			return jsonMapper.writeValueAsString(planningQuery);
//		} catch (JacksonException e) {
//			throw new IllegalStateException("Failed to serialize planner request data.", e);
//		}
//	}
//
//}
