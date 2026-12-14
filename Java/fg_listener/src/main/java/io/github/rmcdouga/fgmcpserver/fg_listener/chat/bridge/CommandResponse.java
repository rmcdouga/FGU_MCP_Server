package io.github.rmcdouga.fgmcpserver.fg_listener.chat.bridge;

public record CommandResponse(
        Boolean ok,
        Data data
) {
    public boolean isConfirmed() {
        return Boolean.TRUE.equals(ok)
                && data != null
                && (Boolean.TRUE.equals(data.delivered()) || Boolean.TRUE.equals(data.duplicate()));
    }

    public record Data(
            Boolean delivered,
            Boolean duplicate
    ) {
        public Data {
            delivered = delivered != null ? delivered : false;
            duplicate = duplicate != null ? duplicate : false;
        }

        public Data(Boolean delivered) {
            this(delivered, false);
        }
    }
}
