package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

import io.github.rmcdouga.fgmcpserver.fg_listener.chat.domain.QueryId;

/** A command dispatched to the FG MCP bridge, with routing/timeout metadata. */
	public record BridgeCommand(
	        Command command,
	        int timeout,
	        String requestId,
	        String serverEpoch
	) {
	    public static Builder builder() {
	        return new Builder();
	    }

	    public static final class Builder {
	        private Command command;
	        private Integer timeout;
	        private String requestId;
	        private String serverEpoch;

	        private Builder() {
	        }

	        public Builder command(Command command) {
	            this.command = command;
	            return this;
	        }

	        public Builder timeout(int timeout) {
	            this.timeout = timeout;
	            return this;
	        }

	        public Builder requestId(String requestId) {
	            this.requestId = requestId;
	            return this;
	        }

	        public Builder serverEpoch(String serverEpoch) {
	            this.serverEpoch = serverEpoch;
	            return this;
	        }

	        public BridgeCommand build() {
	            return new BridgeCommand(command, timeout, requestId, serverEpoch);
	        }
	    }
	    
		/** The action payload. `action` selects the command kind. */
	    public record Command(
	            String action,
	            String queryId,
	            String text,
	            Boolean spoilerFree,
	            Boolean hostOnly,
	            Boolean statusError
	    ) {
	        public static Builder builder() {
	            return new Builder();
	        }

	        public static final class Builder {
	            private String action;
	            private QueryId queryId;
	            private String text;
	            private boolean spoilerFree;
	            private boolean hostOnly;
	            private boolean statusError;

	            private Builder() {
	            }

	            public Builder action(String action) {
	                this.action = action;
	                return this;
	            }

	            public Builder queryId(QueryId queryId) {
	                this.queryId = queryId;
	                return this;
	            }

	            public Builder text(String text) {
	                this.text = text;
	                return this;
	            }

	            public Builder spoilerFree(boolean spoilerFree) {
	                this.spoilerFree = spoilerFree;
	                return this;
	            }

	            public Builder hostOnly(boolean hostOnly) {
	                this.hostOnly = hostOnly;
	                return this;
	            }

	            public Builder statusError(boolean statusError) {
	                this.statusError = statusError;
	                return this;
	            }

	            public Command build() {
	                return new Command(action, queryId.asString(), text, spoilerFree, hostOnly, statusError);
	            }
	        }
	    }
	}
