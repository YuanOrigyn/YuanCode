package com.yuan.yuancode;

import com.yuan.yuancode.code.CodeDefinition;
import com.yuan.yuancode.code.CodeType;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeDefinitionTest {

    @Test
    void startAndEndAreStrictAndBothTypesAreFixed() {
        Instant start = Instant.parse("2026-12-01T00:00:00Z");
        Instant end = Instant.parse("2026-12-31T23:59:59Z");
        CodeDefinition code = new CodeDefinition("AbC123", true, CodeType.PLAYER_LIMIT, null,
                start, end, 0, 1, Duration.ZERO, Duration.ZERO, Set.of(), Set.of(),
                CodeDefinition.IpLimit.disabled(), null, List.of(), List.of());

        assertEquals("AbC123", code.id());
        assertEquals(0, code.globalLimit());
        assertEquals(1, code.perPlayerLimit());
        assertEquals(Duration.ZERO, code.period());
        assertFalse(code.isStarted(start.minusSeconds(1)));
        assertTrue(code.isStarted(start));
        assertFalse(code.isExpired(end.minusSeconds(1)));
        assertTrue(code.isExpired(end));
        assertTrue(code.uuidAllowed(UUID.randomUUID()));
    }

    @Test
    void uuidBoundRequiresWhitelist() {
        Instant start = Instant.parse("2026-12-01T00:00:00Z");
        Instant end = Instant.parse("2026-12-31T23:59:59Z");
        UUID owner = UUID.randomUUID();
        CodeDefinition empty = new CodeDefinition("Empty", true, CodeType.UUID_BOUND, null,
                start, end, 0, 1, Duration.ZERO, Duration.ZERO, Set.of(), Set.of(),
                CodeDefinition.IpLimit.disabled(), null, List.of(), List.of());
        assertFalse(empty.uuidAllowed(owner));

        CodeDefinition bound = new CodeDefinition("Bound", true, CodeType.UUID_BOUND, null,
                start, end, 0, 1, Duration.ZERO, Duration.ZERO, Set.of(owner), Set.of(),
                CodeDefinition.IpLimit.disabled(), null, List.of(), List.of());
        assertTrue(bound.uuidAllowed(owner));
        assertFalse(bound.uuidAllowed(UUID.randomUUID()));
    }

    @Test
    void removedTypesAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> CodeType.parse("ONE_TIME"));
        assertThrows(IllegalArgumentException.class, () -> CodeType.parse("GLOBAL_LIMIT"));
        assertThrows(IllegalArgumentException.class, () -> CodeType.parse("PERIODIC"));
        assertThrows(IllegalArgumentException.class, () -> CodeType.parse("EXPIRING"));
        assertEquals(CodeType.PLAYER_LIMIT, CodeType.parse("PLAYER_LIMIT"));
        assertEquals(CodeType.UUID_BOUND, CodeType.parse("UUID_BOUND"));
    }
}
