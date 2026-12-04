package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springaicommunity.acp.harness.client.AcpHarnessClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.context.ActiveProfiles;

import io.github.rmcdouga.fgmcpserver.fg_listener.FgListenerApplication;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner.PlanningResponse;
import tools.jackson.databind.json.JsonMapper;

// Comment out the @Disabled annotation below to run this test manually
// @Disabled("This test requires a running instance of the Spring AI Harness, which is not available in a CI/CD environment.")
@SpringBootTest(webEnvironment = WebEnvironment.NONE, 
				classes = FgListenerApplication.class,
				properties = { "fglistener.runtime.state.path=springaiharnesschatplannertest.listener.state.json",	// So this test doesn't interfere with the main app's listener.state.json
							   "spring.ai.acp.harness.runtime=github-copilot-cli" 
							 }	
				)
@ActiveProfiles({ "disable-main-app-runner"})
class SpringAiHarnessChatPlannerTest {

	private final ChatPlanner chatPlanner;

	public SpringAiHarnessChatPlannerTest(@Autowired AcpHarnessClient harnessClient, @Autowired JsonMapper jsonMapper) {
		this.chatPlanner = new SpringAiHarnessChatPlanner(
				harnessClient,
				"Instructions: %s\n\nQuery: %s",
				jsonMapper
				);
		super();
	}

	@Test
	void testPlan() {
		// Act
		PlanningResponse result = chatPlanner.plan(
						SessionId.fromString("test-session"), 
						"Please provide a concise and clear answer to the following question.", 
						new ChatPlanner.PlanningQuery(
								"test-query-id",
								"Test question?",
								"TestSender",
								"TestRole",
								"public",
								"TestCharacter",
								"TestCampaign",
								"TestRuleset"
						));
		
		assertThat(result).isNotNull();
		assertThat(result.text()).isNotBlank();
	}

}
