//package io.github.rmcdouga.fgmcpserver.fg_listener.chat;
//
//import static org.assertj.core.api.Assertions.assertThat;
//import static org.assertj.core.api.Assertions.assertThatThrownBy;
//
//import java.nio.charset.StandardCharsets;
//
//import org.junit.jupiter.api.Test;
//
//import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ChatPlanner;
//import tools.jackson.databind.json.JsonMapper;
//
//class PlannerResponseValidatorTest {
//	private final PlannerResponseValidator validator = new PlannerResponseValidator(new JsonMapper());
//
//	@Test
//	void givenValidResponseWithoutNotes_whenValidated_thenParsed() {
//		ChatPlanner.PlanningResponse parsed = validator.validate("""
//				{
//				  "text": "Answer",
//				  "spoiler_free": true,
//				  "host_only": false,
//				  "changes_json": "[]"
//				}
//				""");
//
//		assertThat(parsed.text()).isEqualTo("Answer");
//		assertThat(parsed.spoilerFree()).isTrue();
//		assertThat(parsed.hostOnly()).isFalse();
//		assertThat(parsed.changesJson()).isEqualTo("[]");
//		assertThat(parsed.notesJson()).isNull();
//	}
//
//	@Test
//	void givenValidResponseWithNotes_whenValidated_thenNotesReturned() {
//		ChatPlanner.PlanningResponse parsed = validator.validate("""
//				{
//				  "text": "Answer",
//				  "spoiler_free": true,
//				  "host_only": false,
//				  "changes_json": "[]",
//				  "notes_json": "[]"
//				}
//				""");
//
//		assertThat(parsed.notesJson()).isEqualTo("[]");
//	}
//
//	@Test
//	void givenMissingRequiredField_whenValidated_thenFails() {
//		assertThatThrownBy(() -> validator.validate("""
//				{
//				  "text": "Answer",
//				  "spoiler_free": true,
//				  "host_only": false
//				}
//				""")).isInstanceOf(IllegalArgumentException.class);
//	}
//
//	@Test
//	void givenUnsupportedField_whenValidated_thenFails() {
//		assertThatThrownBy(() -> validator.validate("""
//				{
//				  "text": "Answer",
//				  "spoiler_free": true,
//				  "host_only": false,
//				  "changes_json": "[]",
//				  "extra": 1
//				}
//				""")).isInstanceOf(IllegalArgumentException.class);
//	}
//
//	@Test
//	void givenTooLargeText_whenValidated_thenFails() {
//		String largeText = "x".repeat(16_001);
//		assertThat(largeText.getBytes(StandardCharsets.UTF_8)).hasSize(16_001);
//		assertThatThrownBy(() -> validator.validate("""
//				{
//				  "text": "%s",
//				  "spoiler_free": true,
//				  "host_only": false,
//				  "changes_json": "[]"
//				}
//				""".formatted(largeText))).isInstanceOf(IllegalArgumentException.class);
//	}
//}
