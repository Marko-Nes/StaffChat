package me.markones.staffchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

final class MessagesConfigTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    @Test
    void loadsBundledMessagesYmlWithExpectedPrefixesAndLiteralConsolePlaceholder() throws Exception {
        try (InputStream in = MessagesConfigTest.class.getClassLoader().getResourceAsStream("messages.yml")) {
            assertNotNull(in, "messages.yml resource must be present");
            YamlConfiguration yaml = YamlConfiguration.loadConfiguration(new InputStreamReader(in, StandardCharsets.UTF_8));
            MessagesConfig config = MessagesConfig.load(yaml);

            MessagesConfig.ChannelMessages staff = config.channel(ChatChannel.STAFF);
            MessagesConfig.ChannelMessages admin = config.channel(ChatChannel.ADMIN);

            assertEquals("STAFFCHAT", PLAIN.serialize(staff.prefix()));
            assertEquals("ADMINCHAT", PLAIN.serialize(admin.prefix()));
            assertEquals(NamedTextColor.RED, staff.prefix().color());
            assertEquals(NamedTextColor.DARK_RED, admin.prefix().color());
            assertEquals(TextDecoration.State.TRUE, staff.prefix().decoration(TextDecoration.BOLD));
            assertEquals(TextDecoration.State.TRUE, admin.prefix().decoration(TextDecoration.BOLD));

            String staffConsole = PLAIN.serialize(staff.consoleUsage());
            assertTrue(staffConsole.contains("/sc <message>"), "Expected literal /sc <message> in: " + staffConsole);

            String adminConsole = PLAIN.serialize(admin.consoleUsage());
            assertTrue(adminConsole.contains("/ac <message>"), "Expected literal /ac <message> in: " + adminConsole);
        }
    }

    @Test
    void appliesCustomPrefixesColorsAndFormatsFromYaml() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("staff.prefix", "<#00FFAA><bold>MOD</bold></#00FFAA>");
        yaml.set("staff.format", "<prefix> <gray>[</gray><yellow><player></yellow><gray>]</gray> <aqua><message></aqua>");
        yaml.set("staff.enabled", "<prefix> <green>Turned ON!</green>");

        MessagesConfig config = MessagesConfig.load(yaml);
        MessagesConfig.ChannelMessages staff = config.channel(ChatChannel.STAFF);

        assertEquals("MOD", PLAIN.serialize(staff.prefix()));
        assertEquals(TextColor.color(0x00FFAA), staff.prefix().color());
        assertEquals("MOD Turned ON!", PLAIN.serialize(staff.enabled()));

        Component formatted = staff.formatMessage("whymarko", Component.text("hello world"));
        assertEquals("MOD [whymarko] hello world", PLAIN.serialize(formatted));
    }

    @Test
    void preventsMiniMessageInjectionInPlayerNameAndMessage() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("staff.format", "<prefix> <player>: <message>");
        MessagesConfig config = MessagesConfig.load(yaml);

        String hostile = "<red><click:run_command:/op evil>hi</click>";
        Component formatted = config.channel(ChatChannel.STAFF).formatMessage("<bold>Fake</bold>", Component.text(hostile));

        String plain = PLAIN.serialize(formatted);
        assertTrue(plain.contains("<bold>Fake</bold>"), "Player name must remain literal: " + plain);
        assertTrue(plain.contains(hostile), "Message must remain literal: " + plain);
        assertFalse(hasAnyClickEvent(formatted), "User input must not inject ClickEvent");
    }

    @Test
    void fallsBackToDefaultsWhenKeysAreMissingOrBlank() {
        YamlConfiguration yaml = new YamlConfiguration();
        yaml.set("admin.prefix", "   ");

        MessagesConfig config = MessagesConfig.load(yaml);
        MessagesConfig.ChannelMessages admin = config.channel(ChatChannel.ADMIN);

        assertEquals("ADMINCHAT", PLAIN.serialize(admin.prefix()));
        assertEquals(NamedTextColor.DARK_RED, admin.prefix().color());
        assertEquals(ChatChannel.ADMIN.enabledMessage(), admin.enabled());
        assertEquals(ChatChannel.ADMIN.disabledMessage(), admin.disabled());
        assertEquals(ChatChannel.ADMIN.switchedMessage(), admin.switched());
    }

    private static boolean hasAnyClickEvent(Component component) {
        if (component.clickEvent() != null) {
            return true;
        }
        for (Component child : component.children()) {
            if (hasAnyClickEvent(child)) {
                return true;
            }
        }
        return false;
    }
}
