package io.github.rmcdouga.fgmcpserver.fg_listener.chat.adapters;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class ListenerRuntimeLock implements AutoCloseable {
	private final Path lockPath;
	private final FileChannel channel;
	private final FileLock lock;

	private ListenerRuntimeLock(Path lockPath, FileChannel channel, FileLock lock) {
		this.lockPath = lockPath;
		this.channel = channel;
		this.lock = lock;
	}

	public static ListenerRuntimeLock acquire(Path lockPath) {
		Path absoluteLockPath = lockPath.toAbsolutePath();
		Path parent = absoluteLockPath.getParent();
		try {
			if (parent != null) {
				Files.createDirectories(parent);
			}
			FileChannel channel = FileChannel.open(absoluteLockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
			try {
				FileLock lock = channel.tryLock();
				if (lock == null) {
					channel.close();
					throw new IllegalStateException("FG listener is already running");
				}
				return new ListenerRuntimeLock(absoluteLockPath, channel, lock);
			} catch (OverlappingFileLockException e) {
				channel.close();
				throw new IllegalStateException("FG listener is already running", e);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Failed to acquire runtime lock: " + absoluteLockPath, e);
		}
	}

	public Path lockPath() {
		return lockPath;
	}

	@Override
	public void close() {
		try {
			lock.release();
			channel.close();
		} catch (IOException e) {
			throw new IllegalStateException("Failed to release runtime lock: " + lockPath, e);
		}
	}
}
