package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

import static java.util.Objects.*;

import java.util.Optional;

import org.jspecify.annotations.Nullable;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.CursorLocation;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;

public record BridgeStatus(
        String version,
        Integer protocol,
        String serverEpoch,
        Boolean connected,
        SessionId session,
        @Nullable Double lastSeenSeconds,
        Context context,
        Integer pendingCommands,
        Integer eventCursor,
        @Nullable Integer queryStartCursor
) {
    public BridgeStatus(
            String version,
            Integer protocol,
            String serverEpoch,
            Boolean connected,
            SessionId session,
            @Nullable Double lastSeenSeconds,
            Context context,
            Integer pendingCommands,
            Integer eventCursor
    ) {
        this(version, protocol, serverEpoch, connected, session, lastSeenSeconds,
                context, pendingCommands, eventCursor, eventCursor);
    }

    /** Server context embedded in a {@link BridgeStatus}. */
    public record Context(
            @Nullable String ruleset,
            @Nullable Boolean host,
            @Nullable String version,
            @Nullable String campaign
    ) {
    }
    
    /**
     * Returns true if the bridge is up for any campaign, false otherwise.
     * 
     * @return
     */
    public boolean isBridgeUp() {
    	// connected is true, and host is true
        return connected && requireNonNullElse(context.host(), false);
    }
    /**
     * Returns true if the bridge is up for the specified campaign, false otherwise.
     * 
     * @param campaign - the campaign to check
     * @return
     */
    public boolean isBridgeUp(String campaign) {
        return isBridgeUp() && Optional.ofNullable(context.campaign())
        							   .map(String::trim)
        							   .map(c -> c.equals(campaign))
        							   .orElse(false);
    }

    public CursorLocation initialCursor() {
        Integer cursor = queryStartCursor != null ? queryStartCursor : eventCursor;
        return CursorLocation.fromInteger(cursor != null ? cursor : 0);
    }
}
