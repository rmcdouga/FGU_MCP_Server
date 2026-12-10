package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;

public class ChatPromptPayload {

	/**
	 * Helper for building a {@code parameters} object such as
	 * {@code fg_schema_readArguments}.
	 */
	public static Map<String, Object> objectParameters(String title, Map<String, Object> properties) {
		Map<String, Object> parameters = new LinkedHashMap<>();
		parameters.put("type", "object");
		parameters.put("title", title);
		parameters.put("properties", properties);
		return parameters;
	}

	/**
	 * A single JSON-schema property entry, e.g.
	 * {@code {"type":"string","title":"Record Type","default":""}}.
	 */
	public record Property(String type, String title, Object defaultValue) {

		public Map<String, Object> toMap() {
			Map<String, Object> map = new LinkedHashMap<>();
			map.put("type", type);
			map.put("title", title);
			map.put("default", defaultValue);
			return map;
		}

		public static Property string(String title, String defaultValue) {
			return new Property("string", title, defaultValue);
		}

		public static Property integer(String title, long defaultValue) {
			return new Property("integer", title, defaultValue);
		}

		public static Property bool(String title, boolean defaultValue) {
			return new Property("boolean", title, defaultValue);
		}
	}

	/**
	 * The FG planning request embedded in the payload's user message.
	 * Serialize {@code prefetchedRag} under the JSON key {@code "_prefetched_rag"}
	 * (e.g. Jackson {@code @JsonProperty("_prefetched_rag")}); it is null when the
	 * server did not prefetch RAG passages for this question.
	 */
	public record FgQuery(
			QueryId queryId,
			String question,
			String sender,
			String requesterRole,
			String replyVisibility,
			String character,
			String campaign,
			String ruleset,
			PrefetchedRag prefetchedRag) {

		/** Factory for a request without prefetched RAG passages. */
		public static FgQuery withoutRag(QueryId queryId, String question, String sender,
				String requesterRole, String replyVisibility, String character,
				String campaign, String ruleset) {
			return new FgQuery(queryId, question, sender, requesterRole, replyVisibility,
					character, campaign, ruleset, null);
		}
		/** Factory for a request with prefetched RAG passages. */
		public static FgQuery withRag(QueryId queryId, String question, String sender,
				String requesterRole, String replyVisibility, String character,
				String campaign, String ruleset, PrefetchedRag prefetchedRag) {
			return new FgQuery(queryId, question, sender, requesterRole, replyVisibility,
					character, campaign, ruleset, prefetchedRag);
		}
		
		/** Returns a new builder pre-populated with this request's values. */
		public static Builder builder() {
			return new Builder();
		}

		/** Returns a builder pre-populated with this request's values. */
		public Builder toBuilder() {
			return new Builder()
					.queryId(queryId)
					.question(question)
					.sender(sender)
					.requesterRole(requesterRole)
					.replyVisibility(replyVisibility)
					.character(character)
					.campaign(campaign)
					.ruleset(ruleset)
					.prefetchedRag(prefetchedRag);
		}

		/**
		 * Fluent builder for {@link FgQuery}. Required fields are
		 * {@code queryId}, {@code question}, {@code sender},
		 * {@code requesterRole}, {@code replyVisibility}, {@code character},
		 * {@code campaign} and {@code ruleset}; {@code prefetchedRag} is
		 * optional and defaults to {@code null}.
		 */
		public static final class Builder {

			private QueryId queryId;
			private String question;
			private String sender;
			private String requesterRole;
			private String replyVisibility;
			private String character;
			private String campaign;
			private String ruleset;
			private PrefetchedRag prefetchedRag;

			private Builder() {}

			public Builder queryId(QueryId queryId) {
				this.queryId = queryId;
				return this;
			}

			public Builder question(String question) {
				this.question = question;
				return this;
			}

			public Builder sender(String sender) {
				this.sender = sender;
				return this;
			}

			public Builder requesterRole(String requesterRole) {
				this.requesterRole = requesterRole;
				return this;
			}

			public Builder replyVisibility(String replyVisibility) {
				this.replyVisibility = replyVisibility;
				return this;
			}

			public Builder character(String character) {
				this.character = character;
				return this;
			}

			public Builder campaign(String campaign) {
				this.campaign = campaign;
				return this;
			}

			public Builder ruleset(String ruleset) {
				this.ruleset = ruleset;
				return this;
			}

			public Builder prefetchedRag(PrefetchedRag prefetchedRag) {
				this.prefetchedRag = prefetchedRag;
				return this;
			}

			/**
			 * Builds the {@link FgQuery}.
			 *
			 * @throws IllegalStateException if a required field is missing
			 */
			public FgQuery build() {
				Objects.requireNonNull(queryId, "queryId cannot be null");
				require(question, "question");
				require(sender, "sender");
				require(requesterRole, "requesterRole");
				require(replyVisibility, "replyVisibility");
				Objects.requireNonNull(character, "character cannot be null");
				require(campaign, "campaign");
				require(ruleset, "ruleset");
				return new FgQuery(queryId, question, sender, requesterRole, replyVisibility,
						character, campaign, ruleset, prefetchedRag);
			}

			private static void require(String value, String name) {
				if (value == null || value.isBlank()) {
					throw new IllegalStateException("FgQuery builder requires a non-blank " + name);
				}
			}
		}
	}

	/**
	 * The {@code _prefetched_rag} block produced by the server's RAG prefetch.
	 */
	public record PrefetchedRag(
			String campaignId,
			String visibility,
			List<Match> matches,
			long returnedChars,
			List<String> warnings,
			String instructions,
			boolean alreadySearched) {
	}

	/** One retrieved RAG passage; {@code visibility} is "public" or "gm-private". */
	public record Match(String source, String visibility, String text) {}
}