//package io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports;
//
//import org.jspecify.annotations.Nullable;
//
//import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
//
//public interface ChatPlanner {
//	record PlanningResponse(
//			String text,
//			boolean spoilerFree,
//			boolean hostOnly,
//			String changesJson,
//			@Nullable String notesJson
//	) {
//	}
//
//	record PlanningQuery(
//			String query_id,
//			String question,
//			String sender,
//			String requester_role,
//			String reply_visibility,
//			String character,
//			String campaign,
//			String ruleset
//	) {
//	}
//
//	PlanningResponse plan(SessionId sessionId, String instructions, PlanningQuery planningQuery);
//}
