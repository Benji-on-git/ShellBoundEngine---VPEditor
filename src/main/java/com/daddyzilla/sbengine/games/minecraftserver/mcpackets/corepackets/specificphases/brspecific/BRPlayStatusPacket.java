package com.daddyzilla.sbengine.games.minecraftserver.mcpackets.corepackets.specificphases.brspecific;

public class BRPlayStatusPacket {

    public enum Status {
        LOGIN_SUCCESS(0),
        LOGIN_FAILED_CLIENT(1),
        LOGIN_FAILED_SERVER(2),
        PLAYER_SPAWN(3),
        LOGIN_FAILED_INVALID_TENANT(4),
        LOGIN_FAILED_EDU_VS_NON_EDU(5),
        LOGIN_FAILED_VANILLA_EDU(6),
        LOGIN_FAILED_SERVER_FULL(7);

        private final int code;

        Status(int code) {
            this.code = code;
        }

        public int getCode() {
            return code;
        }

        public static Status fromCode(int code) {
            for (Status s : values()) {
                if (s.code == code) return s;
            }
            return LOGIN_FAILED_SERVER; // fallback
        }
    }

    private Status status;

    public BRPlayStatusPacket() {
    }

    public BRPlayStatusPacket(Status status) {
        this.status = status;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
