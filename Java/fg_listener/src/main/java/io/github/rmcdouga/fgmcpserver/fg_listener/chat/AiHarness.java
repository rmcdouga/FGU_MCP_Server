package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.RequesterRole;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.AiHarnessConnection;
import tools.jackson.databind.json.JsonMapper;

public class AiHarness {
	private final JsonMapper jsonMapper;
	private final AiHarnessConnection aiHarness;

	public AiHarness(JsonMapper jsonMapper, AiHarnessConnection aiHarness) {
		this.jsonMapper = jsonMapper;
		this.aiHarness = aiHarness;
	}

	public PromptBuilder promptBuilder() {
		return new PromptBuilder();
	}
	
	/**
	 * Fluent builder for {@link AiPrompt}. Required fields are
	 * {@code instructions}, {@code messages} and {@code readTools};
	 * {@code finalAnswerSchema} defaults to
	 * {@link SchemaBuilder#aiResponseSchema()} when not set.
	 */
	public final class PromptBuilder {

		private String instructions;
		private List<Message> messages;
		private List<ReadTool> readTools;
		private Map<String, Object> finalAnswerSchema;

		private PromptBuilder() {}

		public PromptBuilder instructions(String instructions) {
			this.instructions = instructions;
			return this;
		}

		public MessagesBuilder messages() {
			return new MessagesBuilder();
		}

		public PromptBuilder readTools(List<ReadTool> readTools) {
			this.readTools = readTools;
			return this;
		}

		public PromptBuilder finalAnswerSchema(Map<String, Object> finalAnswerSchema) {
			this.finalAnswerSchema = finalAnswerSchema;
			return this;
		}

		public AiResponse sendPrompt(SessionId sessionId) {
			String promptJson = buildAsJsonString();
			String responseJson = aiHarness.sendPrompt(sessionId, promptJson);
			// Remove any Markdown code fences from the response, if present
			String cleaned = responseJson.strip().replaceAll("^```[a-zA-Z]*\\s*\\n?", "").replaceAll("\\n?```\\s*$", "").trim();
			if (!cleaned.startsWith("{")) {
				throw new IllegalArgumentException("Planner response is not valid JSON:\n" + cleaned);
			}
			return jsonMapper.readValue(cleaned, AiResponse.class);
		}
		
		/**
		 * Builds the {@link AiPrompt}.
		 *
		 * @throws IllegalStateException if a required field is missing
		 */
		private String buildAsJsonString() {
			if (instructions == null || instructions.isBlank()) {
				throw new IllegalStateException("AcpPayload builder requires a non-blank instructions");
			}
			Objects.requireNonNull(messages, "messages cannot be null");
			Objects.requireNonNull(readTools, "readTools cannot be null");
			if (messages.isEmpty()) {
				throw new IllegalStateException("AcpPayload builder requires at least one message");
			}
			Map<String, Object> schema = finalAnswerSchema != null ? finalAnswerSchema
					: AiResponse.aiResponseSchema();
			return jsonMapper.writeValueAsString(new AiPrompt(instructions, List.copyOf(messages), List.copyOf(readTools), schema));
		}

		public class MessagesBuilder {
			private final List<Message> messages = new java.util.ArrayList<>();

			public MessagesBuilder system(String content) {
				messages.add(Message.system(content));
				return this;
			}

			public MessagesBuilder user(String content) {
				messages.add(Message.user(content));
				return this;
			}

			public MessagesBuilder user(FgChatPrompt content) {
				messages.add(Message.user(jsonMapper.writeValueAsString(content)));
				return this;
			}

			public PromptBuilder build() {
				PromptBuilder.this.messages = List.copyOf(messages);
				return PromptBuilder.this;
			}
		}
		
		/** One transcript entry; content is always a plain string. */
		public record Message(String role, String content) {

			public static Message system(String content) {
				return new Message("system", content);
			}

			public static Message user(String content) {
				return new Message("user", content);
			}
		}

		/** An OpenAI-style function tool declaration. */
		public record ReadTool(String type, FunctionSpec function) {

			public static ReadTool function(String name, String description, Map<String, Object> parameters) {
				return new ReadTool("function", new FunctionSpec(name, description, parameters));
			}

			/** The inner {@code function} object. */
			public record FunctionSpec(String name, String description, Map<String, Object> parameters) {}
		}

		/** Top-level prompt envelope. */
		public record AiPrompt(
				String instructions,
				List<Message> messages,
				List<ReadTool> readTools,
				Map<String, Object> finalAnswerSchema) {
		}
	}

	record AiResponse(
			String text,
			boolean spoilerFree,
			boolean hostOnly,
			String changesJson,
			@Nullable String notesJson
	) {
		/**
		 * Helper for building a {@code parameters} object such as
		 * {@code fg_schema_readArguments}.
		 */
		private static Map<String, Object> objectParameters(String title, Map<String, Object> properties) {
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
		private record Property(String type, String title, Object defaultValue) {

			private Map<String, Object> toMap() {
				Map<String, Object> map = new LinkedHashMap<>();
				map.put("type", type);
				map.put("title", title);
				map.put("default", defaultValue);
				return map;
			}

			private static Property string(String title, String defaultValue) {
				return new Property("string", title, defaultValue);
			}

			private static Property integer(String title, long defaultValue) {
				return new Property("integer", title, defaultValue);
			}

			private static Property bool(String title, boolean defaultValue) {
				return new Property("boolean", title, defaultValue);
			}
		}

		public static Map<String, Object> aiResponseSchema() {
			Map<String, Object> stringSchema = Map.of("type", "string");
			Map<String, Object> boolSchema = Map.of("type", "boolean");
			Map<String, Object> properties = new LinkedHashMap<>();
			properties.put("text", stringSchema);
			properties.put("spoiler_free", boolSchema);
			properties.put("host_only", boolSchema);
			properties.put("changes_json", stringSchema);
			properties.put("notes_json", stringSchema);
			Map<String, Object> schema = new LinkedHashMap<>();
			schema.put("type", "object");
			schema.put("properties", properties);
			schema.put("required", List.of("text", "spoiler_free", "host_only", "changes_json", "notes_json"));
			schema.put("additionalProperties", false);
			return schema;
		}
	}

	/**
	 * The FG planning request embedded in the payload's user message.
	 * Serialize {@code prefetchedRag} under the JSON key {@code "_prefetched_rag"}
	 * (e.g. Jackson {@code @JsonProperty("_prefetched_rag")}); it is null when the
	 * server did not prefetch RAG passages for this question.
	 */
	public record FgChatPrompt(
			QueryId queryId,
			String question,
			String sender,
			RequesterRole requesterRole,
			String replyVisibility,
			String character,
			String campaign,
			String ruleset,
			PrefetchedRag prefetchedRag) {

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
			
			/** One retrieved RAG passage; {@code visibility} is "public" or "gm-private". */
			public record Match(String source, String visibility, String text) {}
		}

		/** Factory for a request without prefetched RAG passages. */
		public static FgChatPrompt withoutRag(QueryId queryId, String question, String sender,
				RequesterRole requesterRole, String replyVisibility, String character,
				String campaign, String ruleset) {
			return new FgChatPrompt(queryId, question, sender, requesterRole, replyVisibility,
					character, campaign, ruleset, null);
		}
		/** Factory for a request with prefetched RAG passages. */
		public static FgChatPrompt withRag(QueryId queryId, String question, String sender,
				RequesterRole requesterRole, String replyVisibility, String character,
				String campaign, String ruleset, PrefetchedRag prefetchedRag) {
			return new FgChatPrompt(queryId, question, sender, requesterRole, replyVisibility,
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
		 * Fluent builder for {@link FgChatPrompt}. Required fields are
		 * {@code queryId}, {@code question}, {@code sender},
		 * {@code requesterRole}, {@code replyVisibility}, {@code character},
		 * {@code campaign} and {@code ruleset}; {@code prefetchedRag} is
		 * optional and defaults to {@code null}.
		 */
		public static final class Builder {

			private QueryId queryId;
			private String question;
			private String sender;
			private RequesterRole requesterRole;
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

			public Builder requesterRole(RequesterRole requesterRole) {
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
			 * Builds the {@link FgChatPrompt}.
			 *
			 * @throws IllegalStateException if a required field is missing
			 */
			public FgChatPrompt build() {
				Objects.requireNonNull(queryId, "queryId cannot be null");
				require(question, "question");
				require(sender, "sender");
				Objects.requireNonNull(requesterRole, "requesterRole cannot be null");
				require(replyVisibility, "replyVisibility");
				Objects.requireNonNull(character, "character cannot be null");
				require(campaign, "campaign");
				require(ruleset, "ruleset");
				return new FgChatPrompt(queryId, question, sender, requesterRole, replyVisibility,
						character, campaign, ruleset, prefetchedRag);
			}

			private static void require(String value, String name) {
				if (value == null || value.isBlank()) {
					throw new IllegalStateException("FgQuery builder requires a non-blank " + name);
				}
			}
		}
	}
}
