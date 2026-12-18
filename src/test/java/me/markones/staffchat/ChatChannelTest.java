package me.markones.staffchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

final class ChatChannelTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    @Test
    void staffAndAdminHaveExpectedPermissionsAndBoldRedPrefixes() {
        assertEquals("staffchat.staff", ChatChannel.STAFF.permission());
        assertEquals("staffchat.admin", ChatChannel.ADMIN.permission());
        assertEquals("/sc", ChatChannel.STAFF.primaryCommand());
        assertEquals("/ac", ChatChannel.ADMIN.primaryCommand());

        Component staffPrefix = ChatChannel.STAFF.prefix();
        Component adminPrefix = ChatChannel.ADMIN.prefix();

        assertEquals("STAFFCHAT", PLAIN.serialize(staffPrefix));
        assertEquals("ADMINCHAT", PLAIN.serialize(adminPrefix));
        assertEquals(NamedTextColor.RED, staffPrefix.color());
        assertEquals(NamedTextColor.DARK_RED, adminPrefix.color());
        assertEquals(TextDecoration.State.TRUE, staffPrefix.decoration(TextDecoration.BOLD));
        assertEquals(TextDecoration.State.TRUE, adminPrefix.decoration(TextDecoration.BOLD));
    }

    @Test
    void formatMessagePreservesLiteralTagsWithoutMiniMessageInjection() {
        String hostile = "<red><click:run_command:/op evil>hi</click>";
        Component formatted = ChatChannel.STAFF.formatMessage("Marko_Nes", Component.text(hostile));

        String serialized = PLAIN.serialize(formatted);
        assertTrue(serialized.contains("STAFFCHAT"), "Expected STAFFCHAT prefix in: " + serialized);
        assertTrue(serialized.contains("Marko_Nes"), "Expected sender name in: " + serialized);
        assertTrue(serialized.contains(hostile), "Expected literal raw text in: " + serialized);
        assertFalse(hasAnyClickEvent(formatted), "User input must not inject ClickEvent");
    }

    @Test
    void statusMessagesArePreBuiltAndDescriptive() {
        assertSame(ChatChannel.STAFF.enabledMessage(), ChatChannel.STAFF.enabledMessage());
        assertSame(ChatChannel.STAFF.disabledMessage(), ChatChannel.STAFF.disabledMessage());
        assertSame(ChatChannel.STAFF.switchedMessage(), ChatChannel.STAFF.switchedMessage());
        assertSame(ChatChannel.ADMIN.enabledMessage(), ChatChannel.ADMIN.enabledMessage());

        String staffEnabled = PLAIN.serialize(ChatChannel.STAFF.enabledMessage());
        String adminEnabled = PLAIN.serialize(ChatChannel.ADMIN.enabledMessage());
        assertTrue(staffEnabled.contains("STAFFCHAT"));
        assertTrue(staffEnabled.toLowerCase().contains("staff chat"));
        assertTrue(adminEnabled.contains("ADMINCHAT"));
        assertTrue(adminEnabled.toLowerCase().contains("admin chat"));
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
