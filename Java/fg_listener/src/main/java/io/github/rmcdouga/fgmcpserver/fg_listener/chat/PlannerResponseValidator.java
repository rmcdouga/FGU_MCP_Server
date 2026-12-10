//package io.github.rmcdouga.fgmcpserver.fg_listener.chat;
//
//import java.nio.charset.StandardCharsets;
//import java.util.HashSet;
//import java.util.Set;
//
//import org.slf4j.Logger;
//import org.slf4j.LoggerFactory;
//
//import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
//import tools.jackson.core.JacksonException;
//import tools.jackson.databind.JsonNode;
//import tools.jackson.databind.json.JsonMapper;
//
//public class PlannerResponseValidator {
//	private static final Logger log = LoggerFactory.getLogger(PlannerResponseValidator.class);
//	private static final int TEXT_MAX_BYTES = 16_000;
//	private static final Set<String> REQUIRED_FIELDS = Set.of("text", "spoiler_free", "host_only", "changes_json");
//	private static final Set<String> OPTIONAL_FIELDS = Set.of("notes_json");
//
//	private final JsonMapper jsonMapper;
//
//	public PlannerResponseValidator(JsonMapper jsonMapper) {
//		this.jsonMapper = jsonMapper;
//	}
//
//	public ChatPlanner.PlanningResponse validate(String rawResponse) {
//		try {
//			log.debug("Validating planner response: {}", rawResponse);
//			JsonNode root = jsonMapper.readTree(rawResponse);
//			if (root == null || !root.isObject()) {
//				throw new IllegalArgumentException("Planner response must be a JSON object.");
//			}
//
//			Set<String> fields = new HashSet<>();
//			root.propertyStream().forEach(prop -> fields.add(prop.getKey()));
//			if (!fields.containsAll(REQUIRED_FIELDS)) {
//				throw new IllegalArgumentException("Planner response missing required fields.");
//			}
//			fields.removeAll(REQUIRED_FIELDS);
//			fields.removeAll(OPTIONAL_FIELDS);
//			if (!fields.isEmpty()) {
//				throw new IllegalArgumentException("Planner response contains unsupported fields: " + fields);
//			}
//
//			String text = requireString(root, "text");
//			if (text.isBlank()) {
//				throw new IllegalArgumentException("Planner response text cannot be blank.");
//			}
//			if (text.getBytes(StandardCharsets.UTF_8).length > TEXT_MAX_BYTES) {
//				throw new IllegalArgumentException("Planner response text exceeds max bytes.");
//			}
//			boolean spoilerFree = requireBoolean(root, "spoiler_free");
//			boolean hostOnly = requireBoolean(root, "host_only");
//			String changesJson = requireString(root, "changes_json");
//			String notesJson = optionalString(root, "notes_json");
//			return new ChatPlanner.PlanningResponse(text, spoilerFree, hostOnly, changesJson, notesJson);
//		} catch (JacksonException e) {
//			throw new IllegalArgumentException("Planner response is not valid JSON.", e);
//		}
//	}
//
//	private static String requireString(JsonNode node, String fieldName) {
//		JsonNode field = node.get(fieldName);
//		if (field == null || !field.isTextual()) {
//			throw new IllegalArgumentException("Planner response field must be a string: " + fieldName);
//		}
//		return field.textValue();
//	}
//
//	private static boolean requireBoolean(JsonNode node, String fieldName) {
//		JsonNode field = node.get(fieldName);
//		if (field == null || !field.isBoolean()) {
//			throw new IllegalArgumentException("Planner response field must be a boolean: " + fieldName);
//		}
//		return field.booleanValue();
//	}
//
//	private static String optionalString(JsonNode node, String fieldName) {
//		JsonNode field = node.get(fieldName);
//		if (field == null || field.isNull()) {
//			return null;
//		}
//		if (!field.isTextual()) {
//			throw new IllegalArgumentException("Planner response field must be a string when present: " + fieldName);
//		}
//		return field.textValue();
//	}
//}
