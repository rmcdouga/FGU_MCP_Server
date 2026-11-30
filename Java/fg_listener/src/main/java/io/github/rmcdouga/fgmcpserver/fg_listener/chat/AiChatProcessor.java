package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.time.Duration;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatRetriever;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;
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
	private final ListenerStateStore listenerStateStore;
	private ListenerState listenerState;	// Holds the state of the listener, including the status of chat messages and cursor position.
	
	// State
	private boolean stopProcessing = false;	// Flag to indicate whether the processing should be stopped.
	
	
	public AiChatProcessor(ChatRetriever chatRetriever, ExecutorService executorService, ListenerState listenerState, ListenerStateStore listenerStateStore) {
		this.chatRetriever = chatRetriever;
		this.executorService = executorService;
		this.listenerState = listenerState;
		this.listenerStateStore = listenerStateStore;
	}
	
	public void startProcessing() {
		while (!stopProcessing) {
			chatRetriever.pollForChatEvents(listenerState.cursor(), WAIT_TIME)
					     .ifPresent(this::run);
		}
	}
	
	public void stopProcessing() throws InterruptedException {
		stopProcessing = true;
		executorService.shutdown();
		executorService.awaitTermination(1, TimeUnit.MINUTES);
	}
	
	
	private void run(QueryBatch queryBatch) {
		for (var query : queryBatch.queries()) {
			// Update the status of each chat message to "processing" in the listener state.
			log.info("Processing chat message: " + query.request().question());
			// Update the status of each chat message to "posting" in the listener state.
			// Post the response back to the bridge using the chatRetriever.
			// Update the status of each chat message to "done" in the listener state.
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
