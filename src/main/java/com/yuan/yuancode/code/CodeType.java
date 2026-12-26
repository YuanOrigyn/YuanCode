package com.yuan.yuancode.code;

import java.util.Locale;

/**
 * YuanCode supports exactly two redemption-code types. Both are time-limited:
 * {@code start} and {@code end} are required and strictly enforced.
 */
public enum CodeType {
    /** Unlimited for the whole server, but each player may claim exactly once. */
    PLAYER_LIMIT,
    /** Only the UUIDs in uuid.whitelist may claim, each exactly once. */
    UUID_BOUND;

    public static CodeType parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Missing code type");
        }
        return switch (input.trim().toUpperCase(Locale.ROOT)) {
            case "PLAYER_LIMIT", "PER_PLAYER", "PER_PLAYER_LIMIT", "PLAYER", "PERSONAL" -> PLAYER_LIMIT;
            case "UUID_BOUND", "UUID", "BOUND", "PLAYER_BOUND", "UUID_ONCE" -> UUID_BOUND;
            default -> throw new IllegalArgumentException("Unknown code type: " + input);
        };
    }
}
