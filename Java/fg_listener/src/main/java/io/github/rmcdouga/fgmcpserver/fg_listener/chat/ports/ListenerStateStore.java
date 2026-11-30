package io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.ListenerState;

public interface ListenerStateStore {
	ListenerState load();

	void save(ListenerState state);
}
