package io.github.rmcdouga.fgmcpserver.fg_listener.chat;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import org.jspecify.annotations.Nullable;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ChatPromptPayload.PrefetchedRag;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.AiHarness;
import tools.jackson.databind.json.JsonMapper;

public class AiModel {
	
	
	private final JsonMapper jsonMapper;

	public AiModel(JsonMapper jsonMapper, AiHarness aiHarness) {
		this.jsonMapper = jsonMapper;
	}
	
	/** Top-level prompt envelope. */
	public record AiPrompt(
			String instructions,
			List<Message> messages,
			List<ReadTool> readTools,
			Map<String, Object> finalAnswerSchema) {

		/** Convenience factory for the standard message list. */
		public static AiPrompt of(String instructions, Message system, Message user, List<ReadTool> readTools) {
			return new AiPrompt(instructions, List.of(system, user), readTools, SchemaBuilder.finalAnswerSchema());
		}

		/** Returns a new builder for an {@link AiPrompt}. */
		public static Builder builder() {
			return new Builder();
		}

		/** Returns a builder pre-populated with this payload's values. */
		public Builder toBuilder() {
			return new Builder()
					.instructions(instructions)
					.messages(messages)
					.readTools(readTools)
					.finalAnswerSchema(finalAnswerSchema);
		}

		/**
		 * Fluent builder for {@link AiPrompt}. Required fields are
		 * {@code instructions}, {@code messages} and {@code readTools};
		 * {@code finalAnswerSchema} defaults to
		 * {@link SchemaBuilder#finalAnswerSchema()} when not set.
		 */
		public static final class Builder {

			private String instructions;
			private List<Message> messages;
			private List<ReadTool> readTools;
			private Map<String, Object> finalAnswerSchema;

			private Builder() {}

			public Builder instructions(String instructions) {
				this.instructions = instructions;
				return this;
			}

			public Builder messages(List<Message> messages) {
				this.messages = messages;
				return this;
			}

			public Builder readTools(List<ReadTool> readTools) {
				this.readTools = readTools;
				return this;
			}

			public Builder finalAnswerSchema(Map<String, Object> finalAnswerSchema) {
				this.finalAnswerSchema = finalAnswerSchema;
				return this;
			}

			/**
			 * Builds the {@link AiPrompt}.
			 *
			 * @throws IllegalStateException if a required field is missing
			 */
			public AiPrompt build() {
				if (instructions == null || instructions.isBlank()) {
					throw new IllegalStateException("AcpPayload builder requires a non-blank instructions");
				}
				Objects.requireNonNull(messages, "messages cannot be null");
				Objects.requireNonNull(readTools, "readTools cannot be null");
				if (messages.isEmpty()) {
					throw new IllegalStateException("AcpPayload builder requires at least one message");
				}
				Map<String, Object> schema = finalAnswerSchema != null ? finalAnswerSchema
						: SchemaBuilder.finalAnswerSchema();
				return new AiPrompt(instructions, List.copyOf(messages), List.copyOf(readTools), schema);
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

	}

	/** Builds the fixed final-answer JSON Schema produced by listener.py SCHEMA. */
	private static final class SchemaBuilder {

		private SchemaBuilder() {}

		public static Map<String, Object> finalAnswerSchema() {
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

	record AiResponse(
			String text,
			boolean spoilerFree,
			boolean hostOnly,
			String changesJson,
			@Nullable String notesJson
	) {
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
			String requesterRole,
			String replyVisibility,
			String character,
			String campaign,
			String ruleset,
			PrefetchedRag prefetchedRag) {

		/** Factory for a request without prefetched RAG passages. */
		public static FgChatPrompt withoutRag(QueryId queryId, String question, String sender,
				String requesterRole, String replyVisibility, String character,
				String campaign, String ruleset) {
			return new FgChatPrompt(queryId, question, sender, requesterRole, replyVisibility,
					character, campaign, ruleset, null);
		}
		/** Factory for a request with prefetched RAG passages. */
		public static FgChatPrompt withRag(QueryId queryId, String question, String sender,
				String requesterRole, String replyVisibility, String character,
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
			 * Builds the {@link FgChatPrompt}.
			 *
			 * @throws IllegalStateException if a required field is missing
			 */
			public FgChatPrompt build() {
				Objects.requireNonNull(queryId, "queryId cannot be null");
				require(question, "question");
				require(sender, "sender");
				require(requesterRole, "requesterRole");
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

	
	public AiResponse sendPrompt(AiPrompt prompt) {
		return null; // TODO: Implement the method to send the prompt to the AI model and return the response
	}
}
