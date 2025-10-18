package com.wrightpyt.bot;

import com.wrightpyt.bot.admin.SQLManager;

import java.sql.Timestamp;

public class Warning {

    private String playerId, warnerId, reason, status;
    private Timestamp timestamp;
    private int id;

    public Warning(String playerId, String warnerId, String reason) {
        this.playerId = playerId;
        this.warnerId = warnerId;
        this.reason = reason;
        this.timestamp = new Timestamp(System.currentTimeMillis());
        this.id = SQLManager.getWarnings(playerId).size() + 1;
        this.status = "ACTIVE";
    }

    public Warning(String playerId, String warnerId, String reason, Timestamp timestamp, int id, String status) {
        this.playerId = playerId;
        this.warnerId = warnerId;
        this.reason = reason;
        this.timestamp = timestamp;
        this.id = id;
        this.status = status;
    }

    public String getPlayerId() {
        return playerId;
    }

    public String getWarnerId() {
        return warnerId;
    }

    public String getReason() {
        return reason;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    public int getId() {
        return id;
    }

    public String getStatus() {
        return status;
    }
}
