package io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports;

import java.time.Duration;
import java.util.Optional;

public interface BridgeConnection {
	Optional<String> bridgeStatus();
	Optional<String> pollForChatEvents(int cursor, Duration waitTime);
	Optional<String> bridgeCommand(String bridgeCommand);
}
