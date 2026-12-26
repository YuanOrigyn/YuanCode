package com.yuan.yuancode;

import com.yuan.yuancode.code.CodeDefinition;
import com.yuan.yuancode.code.CodeParser;
import com.yuan.yuancode.code.CodeType;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CodeParserTest {

    @Test
    void sampleCodesFileParses() throws Exception {
        YamlConfiguration yaml;
        try (var stream = getClass().getResourceAsStream("/codes.yml")) {
            assertNotNull(stream);
            yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
        }
        List<String> warnings = new ArrayList<>();
        CodeParser parser = new CodeParser(ZoneId.of("Asia/Shanghai"), "yyyy-MM-dd HH:mm:ss", warnings::add);
        Map<String, CodeDefinition> parsed = parser.parse(yaml.getConfigurationSection("codes"));

        assertEquals(2, parsed.size(), warnings.toString());
        assertTrue(parsed.containsKey("PlayerOnce2026"));
        assertTrue(parsed.containsKey("VipPlayerOnce7Kx9"));

        CodeDefinition playerOnce = parsed.get("PlayerOnce2026");
        assertEquals(CodeType.PLAYER_LIMIT, playerOnce.type());
        assertEquals(0, playerOnce.globalLimit());
        assertEquals(1, playerOnce.perPlayerLimit());
        assertNotNull(playerOnce.startAt());
        assertNotNull(playerOnce.endAt());
        assertTrue(playerOnce.uuidWhitelist().isEmpty());

        CodeDefinition vip = parsed.get("VipPlayerOnce7Kx9");
        assertEquals(CodeType.UUID_BOUND, vip.type());
        assertEquals(0, vip.globalLimit());
        assertEquals(1, vip.perPlayerLimit());
        assertNotNull(vip.startAt());
        assertNotNull(vip.endAt());
        assertEquals(1, vip.uuidWhitelist().size());
        assertTrue(warnings.isEmpty(), warnings.toString());
    }
}
