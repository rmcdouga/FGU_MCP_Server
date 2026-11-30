package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ListenerState;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports.ListenerStateStore;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

public class FileListenerStateStore implements ListenerStateStore {
	private final JsonMapper jsonMapper;
	private final Path statePath;

	public FileListenerStateStore(JsonMapper jsonMapper, Path statePath) {
		this.jsonMapper = jsonMapper;
		this.statePath = statePath;
	}

	@Override
	public ListenerState load() {
		if (!Files.exists(statePath)) {
			return ListenerState.empty();
		}
		try {
			ListenerState persisted = jsonMapper.readValue(Files.readString(statePath), ListenerState.class);
			return persisted.recoverInterruptedJobs();
		} catch (JacksonException e) {
			throw new IllegalStateException("Failed to parse listener state file: " + statePath, e);
		} catch (IOException e) {
			throw new IllegalStateException("Failed to read listener state file: " + statePath, e);
		}
	}

	@Override
	public void save(ListenerState state) {
		Path absolutePath = statePath.toAbsolutePath();
		Path parent = absolutePath.getParent();
		try {
			if (parent != null) {
				Files.createDirectories(parent);
			}
			Path tempPath = Files.createTempFile(parent, "listener-state-", ".json");
			try {
				String json = jsonMapper.writerWithDefaultPrettyPrinter().writeValueAsString(state);
				Files.writeString(tempPath, json, StandardCharsets.UTF_8, StandardOpenOption.TRUNCATE_EXISTING);
				try {
					Files.move(tempPath, absolutePath, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
				} catch (AtomicMoveNotSupportedException ex) {
					Files.move(tempPath, absolutePath, StandardCopyOption.REPLACE_EXISTING);
				}
			} finally {
				Files.deleteIfExists(tempPath);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Failed to persist listener state file: " + absolutePath, e);
		}
	}
}
