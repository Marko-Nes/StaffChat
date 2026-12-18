package me.markones.staffchat;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

final class ChannelCommandTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    @Test
    void bareCommandTogglesChannelOnOffAndSwitchesWithFeedback() {
        ToggleManager toggleManager = new ToggleManager();
        Player player = mockPlayer("Marko_Nes", true, true);
        CommandSender console = mock(CommandSender.class);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(player), console);

        ChannelCommand staffCmd = new ChannelCommand(ChatChannel.STAFF, toggleManager, dispatcher);
        ChannelCommand adminCmd = new ChannelCommand(ChatChannel.ADMIN, toggleManager, dispatcher);
        CommandSourceStack source = mockSource(player);

        staffCmd.execute(source, new String[0]);
        assertEquals(Optional.of(ChatChannel.STAFF), toggleManager.getChannel(player.getUniqueId()));
        verify(player).sendMessage(ChatChannel.STAFF.enabledMessage());

        adminCmd.execute(source, new String[0]);
        assertEquals(Optional.of(ChatChannel.ADMIN), toggleManager.getChannel(player.getUniqueId()));
        verify(player).sendMessage(ChatChannel.ADMIN.switchedMessage());

        adminCmd.execute(source, new String[0]);
        assertEquals(Optional.empty(), toggleManager.getChannel(player.getUniqueId()));
        verify(player).sendMessage(ChatChannel.ADMIN.disabledMessage());
    }

    @Test
    void commandWithMessageSendsOneShotWithoutChangingToggleState() {
        ToggleManager toggleManager = new ToggleManager();
        Player sender = mockPlayer("Marko_Nes", true, true);
        Player otherStaff = mockPlayer("Helper1", true, false);
        Player otherAdmin = mockPlayer("Admin1", false, true);
        CommandSender console = mock(CommandSender.class);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(sender, otherStaff, otherAdmin), console);

        ChannelCommand staffCmd = new ChannelCommand(ChatChannel.STAFF, toggleManager, dispatcher);
        ChannelCommand adminCmd = new ChannelCommand(ChatChannel.ADMIN, toggleManager, dispatcher);
        CommandSourceStack source = mockSource(sender);

        // Untoggled -> /sc hello team -> stays untoggled
        staffCmd.execute(source, new String[]{"hello", "team"});
        assertEquals(Optional.empty(), toggleManager.getChannel(sender.getUniqueId()));

        ArgumentCaptor<Component> staffMsg = ArgumentCaptor.forClass(Component.class);
        verify(otherStaff).sendMessage(staffMsg.capture());
        assertTrue(PLAIN.serialize(staffMsg.getValue()).contains("hello team"));
        verify(otherAdmin, never()).sendMessage(any(Component.class));

        // Toggle STAFF ON, then send /ac urgent notice -> must stay toggled in STAFF
        staffCmd.execute(source, new String[0]);
        assertEquals(Optional.of(ChatChannel.STAFF), toggleManager.getChannel(sender.getUniqueId()));

        adminCmd.execute(source, new String[]{"urgent", "notice"});
        assertEquals(Optional.of(ChatChannel.STAFF), toggleManager.getChannel(sender.getUniqueId()));
        ArgumentCaptor<Component> adminMsg = ArgumentCaptor.forClass(Component.class);
        verify(otherAdmin).sendMessage(adminMsg.capture());
        assertTrue(PLAIN.serialize(adminMsg.getValue()).contains("urgent notice"));

        // While still toggled in STAFF, /sc quick check -> must stay toggled in STAFF (NOT disable!)
        staffCmd.execute(source, new String[]{"quick", "check"});
        assertEquals(Optional.of(ChatChannel.STAFF), toggleManager.getChannel(sender.getUniqueId()));
        verify(otherStaff, times(2)).sendMessage(any(Component.class));
    }

    @Test
    void blankArgumentsDoNotBroadcastEmptyMessage() {
        ToggleManager toggleManager = new ToggleManager();
        Player player = mockPlayer("Marko_Nes", true, false);
        Player otherStaff = mockPlayer("Helper1", true, false);
        CommandSender console = mock(CommandSender.class);
        when(console.hasPermission("staffchat.staff")).thenReturn(true);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(player, otherStaff), console);

        ChannelCommand staffCmd = new ChannelCommand(ChatChannel.STAFF, toggleManager, dispatcher);

        staffCmd.execute(mockSource(player), new String[]{"   ", ""});
        assertEquals(Optional.of(ChatChannel.STAFF), toggleManager.getChannel(player.getUniqueId()));
        verify(otherStaff, never()).sendMessage(any(Component.class));

        staffCmd.execute(mockSource(console), new String[]{"   "});
        verify(console).sendMessage(ChatChannel.STAFF.consoleUsageMessage());
        verify(otherStaff, never()).sendMessage(any(Component.class));
    }

    @Test
    void deniesUnauthorizedSenderAndReportsPermissionNode() {
        ToggleManager toggleManager = new ToggleManager();
        Player unauthorized = mockPlayer("NoPerms", false, false);
        Player staff = mockPlayer("Helper1", true, false);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(unauthorized, staff), null);

        ChannelCommand staffCmd = new ChannelCommand(ChatChannel.STAFF, toggleManager, dispatcher);

        assertEquals("staffchat.staff", staffCmd.permission());
        assertFalse(staffCmd.canUse(unauthorized));
        assertTrue(staffCmd.canUse(staff));

        staffCmd.execute(mockSource(unauthorized), new String[]{"sneaky"});
        verify(unauthorized).sendMessage(ChatChannel.STAFF.noPermissionMessage());
        verify(staff, never()).sendMessage(any(Component.class));
        assertEquals(Optional.empty(), toggleManager.getChannel(unauthorized.getUniqueId()));
    }

    @Test
    void consoleCanSendOneShotMessageAndGetsUsageOnBareCommand() {
        ToggleManager toggleManager = new ToggleManager();
        Player staff = mockPlayer("Helper1", true, false);
        CommandSender console = mock(CommandSender.class);
        when(console.hasPermission("staffchat.staff")).thenReturn(true);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(staff), console);

        ChannelCommand staffCmd = new ChannelCommand(ChatChannel.STAFF, toggleManager, dispatcher);

        staffCmd.execute(mockSource(console), new String[0]);
        verify(console).sendMessage(ChatChannel.STAFF.consoleUsageMessage());
        verify(staff, never()).sendMessage(any(Component.class));

        staffCmd.execute(mockSource(console), new String[]{"server", "restarting"});
        ArgumentCaptor<Component> captor = ArgumentCaptor.forClass(Component.class);
        verify(staff).sendMessage(captor.capture());
        String plain = PLAIN.serialize(captor.getValue());
        assertTrue(plain.contains("STAFFCHAT"));
        assertTrue(plain.contains("Console"));
        assertTrue(plain.contains("server restarting"));
    }

    private static Player mockPlayer(String name, boolean hasStaff, boolean hasAdmin) {
        Player player = mock(Player.class);
        UUID uuid = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(uuid);
        when(player.getName()).thenReturn(name);
        when(player.hasPermission("staffchat.staff")).thenReturn(hasStaff);
        when(player.hasPermission("staffchat.admin")).thenReturn(hasAdmin);
        return player;
    }

    private static CommandSourceStack mockSource(CommandSender sender) {
        CommandSourceStack source = mock(CommandSourceStack.class);
        when(source.getSender()).thenReturn(sender);
        return source;
    }
}
