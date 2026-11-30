package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.util.List;

import org.jspecify.annotations.Nullable;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.JobState;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionIdentity;

public record ListenerState(
		@Nullable SessionIdentity identity,
		@Nullable String campaign,
		CursorLocation cursor,
		List<Job> jobs
) {
	public ListenerState {
		cursor = cursor == null ? CursorLocation.ZERO : cursor;
		jobs = jobs == null ? List.of() : List.copyOf(jobs);
	}

	public static ListenerState empty() {
		return new ListenerState(null, null, CursorLocation.ZERO, List.of());
	}

	public ListenerState withCursor(CursorLocation nextCursor) {
		return new ListenerState(identity, campaign, nextCursor, jobs);
	}

	public static ListenerState forSession(SessionIdentity identity, String campaign, CursorLocation cursor) {
		return new ListenerState(identity, campaign, cursor, List.of());
	}

	public ListenerState recoverInterruptedJobs() {
		return new ListenerState(identity, campaign, cursor, jobs.stream()
				.map(Job::recoverAfterShutdown)
				.toList());
	}

	public record Job(JobState state, JobRequest request) {
		public Job {
			state = state == null ? JobState.QUEUED : state;
		}

		public Job recoverAfterShutdown() {
			return new Job(state.recoverAfterShutdown(), request);
		}
	}

	public record JobRequest(
			QueryId queryId,
			String question,
			String sender,
			String requesterRole,
			String replyVisibility,
			String character,
			String campaign,
			String ruleset
	) {
	}
}
