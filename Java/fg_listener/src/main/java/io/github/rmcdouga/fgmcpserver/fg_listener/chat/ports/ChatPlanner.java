package io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports;

import org.jspecify.annotations.Nullable;

public interface ChatPlanner {
	record PlanningResponse(
			String text,
			boolean spoilerFree,
			boolean hostOnly,
			String changesJson,
			@Nullable String notesJson
	) {
	}

	PlanningResponse plan(ChatRetriever.QueryBatch.QueryEntry queryEntry);
}
