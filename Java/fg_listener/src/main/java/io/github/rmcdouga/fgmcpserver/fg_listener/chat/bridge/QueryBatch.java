package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

import java.util.List;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.RequesterRole;
import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.SessionId;

/** A batch of pending chat queries returned by the FG MCP bridge. */
public record QueryBatch(
        List<QueryEntry> queries,
        Integer cursor,
        Boolean missedEntries,
        String serverEpoch,
        SessionId session
) {

    /** A single query: the routing instructions, the raw request, and metadata. */
    public record QueryEntry(
            String instructions,
            ChatRequest request,
            String wrappedQuery,
            Integer sequence
    ) {
    }

    /** The per-query request fields supplied by the server. */
    public record ChatRequest(
            QueryId queryId,
            String question,
            String sender,
            RequesterRole requesterRole,
            String replyVisibility,
            String character,
            String campaign,
            String ruleset
    ) {
    }
}

