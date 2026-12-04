package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CampaignLock;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionIdentity;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatRetriever;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner.PlanningQuery;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatRetriever.QueryBatch;

/**
 * Handles the processing of AI chat messages. 
 * This class is responsible for managing the incoming chat messages and delegating them to individual chat message processors.
 * It manages the threading and execution of chat message processing.
 */
public class AiChatProcessor {
	private static final Logger log = LoggerFactory.getLogger(AiChatProcessor.class);
	private final Duration WAIT_TIME = Duration.ofSeconds(10);
	
	private final ChatRetriever chatRetriever;	// Used for retrieving chat messages from the bridge.
	private final ExecutorService executorService;	// Used for executing chat message processing in separate threads.
	private final ChatPlanner chatPlanner;
	private final ListenerStateStore listenerStateStore;
	private final CampaignLock campaignLock;
	private ListenerState listenerState;	// Holds the state of the listener, including the status of chat messages and cursor position.
	// These are temporarily here until we can refactor the ChatPlanner to not require them.
	
	// State
	private boolean stopProcessing = false;	// Flag to indicate whether the processing should be stopped.
	
	
	public AiChatProcessor(ChatRetriever chatRetriever, ExecutorService executorService, ChatPlanner chatPlanner,
			ListenerState listenerState, ListenerStateStore listenerStateStore, CampaignLock campaignLock) {
		this.chatRetriever = chatRetriever;
		this.executorService = executorService;
		this.chatPlanner = chatPlanner;
		this.listenerState = listenerState;
		this.listenerStateStore = listenerStateStore;
		this.campaignLock = campaignLock;
	}
	
	public void startProcessing() {
		while (!stopProcessing) {
			pollOnce(WAIT_TIME);
		}
	}

	public void runOnce() {
		pollOnce(WAIT_TIME);
	}
	
	public void stopProcessing() throws InterruptedException {
		stopProcessing = true;
		executorService.shutdown();
		executorService.awaitTermination(1, TimeUnit.MINUTES);
	}
	
	private void pollOnce(Duration waitTime) {
		chatRetriever.bridgeStatus().ifPresent(status -> {
			if (!status.isBridgeUp()) {
				return;
			}
			if (status.context() == null || status.session() == null || status.serverEpoch() == null) {
				return;
			}
			String connectedCampaign = status.context().campaign();
			if (connectedCampaign == null || connectedCampaign.isBlank()) {
				return;
			}
			if (!campaignLock.matches(connectedCampaign)) {
				log.info("Campaign lock active for {}; connected campaign is {}. Idling until match.",
						campaignLock.campaign().orElse(""), connectedCampaign);
				return;
			}

			var identity = new SessionIdentity(status.serverEpoch(), status.session());
			if (!isCurrentSession(identity, connectedCampaign)) {
				listenerState = ListenerState.forSession(identity, connectedCampaign, status.initialCursor());
				listenerStateStore.save(listenerState);
			}

			chatRetriever.pollForChatEvents(listenerState.cursor(), waitTime)
					.ifPresent(queryBatch -> onQueryBatch(queryBatch, identity, connectedCampaign, status.initialCursor()));
		});
	}

	private void onQueryBatch(QueryBatch queryBatch, SessionIdentity expectedIdentity,
			String campaign, CursorLocation initialCursor) {
		if (!Objects.equals(queryBatch.serverEpoch(), expectedIdentity.serverEpoch())
				|| !Objects.equals(queryBatch.session(), expectedIdentity.sessionId())) {
			log.info("Bridge session changed while polling; resetting listener state");
			listenerState = ListenerState.forSession(expectedIdentity, campaign, initialCursor);
			listenerStateStore.save(listenerState);
			return;
		}
		run(queryBatch);
	}

	private boolean isCurrentSession(SessionIdentity identity, String campaign) {
		return listenerState.identity() != null
				&& listenerState.identity().matches(identity)
				&& Objects.equals(listenerState.campaign(), campaign);
	}
	
	private void run(QueryBatch queryBatch) {
		for (var query : queryBatch.queries()) {

			var plan = chatPlanner.plan(query.request().queryId().sessionId(), query.instructions(), new PlanningQuery(
					query.request().queryId().asString(),
					query.request().question(),
					query.request().sender(),
					query.request().requesterRole(),
					query.request().replyVisibility(),
					query.request().character(),
					query.request().campaign(),
					query.request().ruleset()));
			log.info("Planned query {} with hostOnly={} spoilerFree={}",
					query.request().queryId().asString(), plan.hostOnly(), plan.spoilerFree());
		}
		listenerState = listenerState.withCursor(CursorLocation.fromInteger(queryBatch.cursor()));
		listenerStateStore.save(listenerState);
	}

	/**
	 * Processes an individual chat message.
	 * It uses a single thread to process the message.
	 * 
	 */
	public class AiChatMessageProcessor {
		
		public void run() {
//			// Process the chat message here.
//			// This is where you would implement the logic to handle the AI chat message.
//			
//			// Example: You could send a response back using the chatRetriever.
//			String response = "Response to: " + chatMessage;
//			chatRetriever.sendChatResponse(response);
		}
	}
}
