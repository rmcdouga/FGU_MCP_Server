package io.github.rmcdouga.fgmcpserver.fg_listener.chat.ports;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;

public interface AiHarnessConnection {

	String sendPrompt(SessionId sessionId, String prompt);

}
