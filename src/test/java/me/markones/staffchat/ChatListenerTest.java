package me.markones.staffchat;

import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerQuitEvent;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.Mockito.*;

final class ChatListenerTest {

    private static final PlainTextComponentSerializer PLAIN = PlainTextComponentSerializer.plainText();

    @Test
    void ignoresUntoggledPlayerChatWithoutCancelling() {
        ToggleManager toggleManager = new ToggleManager();
        Player sender = mockPlayer("Marko_Nes", true, false);
        Player staff = mockPlayer("Helper1", true, false);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(sender, staff), null);
        ChatListener listener = new ChatListener(toggleManager, dispatcher);

        AsyncChatEvent event = mockChatEvent(sender, Component.text("public hello"));
        listener.onAsyncChat(event);

        verify(event, never()).setCancelled(anyBoolean());
        verify(staff, never()).sendMessage(any(Component.class));
    }

    @Test
    void routesToggledPlayerChatToChannelAndCancelsPublicEvent() {
        ToggleManager toggleManager = new ToggleManager();
        Player sender = mockPlayer("Marko_Nes", true, false);
        Player otherStaff = mockPlayer("Helper1", true, false);
        Player regular = mockPlayer("Player1", false, false);
        CommandSender console = mock(CommandSender.class);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(sender, otherStaff, regular), console);
        ChatListener listener = new ChatListener(toggleManager, dispatcher);

        toggleManager.toggle(sender.getUniqueId(), ChatChannel.STAFF);

        AsyncChatEvent event = mockChatEvent(sender, Component.text("watching hacker"));
        listener.onAsyncChat(event);

        verify(event).setCancelled(true);
        ArgumentCaptor<Component> captor = ArgumentCaptor.forClass(Component.class);
        verify(otherStaff).sendMessage(captor.capture());
        verify(console).sendMessage(captor.getValue());
        verify(regular, never()).sendMessage(any(Component.class));

        String plain = PLAIN.serialize(captor.getValue());
        assertTrue(plain.contains("STAFFCHAT"));
        assertTrue(plain.contains("Marko_Nes"));
        assertTrue(plain.contains("watching hacker"));
    }

    @Test
    void cancelsAndClearsToggleWhenPermissionRevokedMidSession() {
        ToggleManager toggleManager = new ToggleManager();
        Player sender = mockPlayer("DemotedAdmin", false, true);
        Player otherAdmin = mockPlayer("Owner1", false, true);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(sender, otherAdmin), null);
        ChatListener listener = new ChatListener(toggleManager, dispatcher);

        toggleManager.toggle(sender.getUniqueId(), ChatChannel.ADMIN);
        // Simulate LuckPerms revoking staffchat.admin mid-session
        when(sender.hasPermission("staffchat.admin")).thenReturn(false);

        AsyncChatEvent event = mockChatEvent(sender, Component.text("secret info"));
        listener.onAsyncChat(event);

        verify(event).setCancelled(true);
        assertEquals(Optional.empty(), toggleManager.getChannel(sender.getUniqueId()));
        verify(sender).sendMessage(ChatChannel.ADMIN.permissionRevokedMessage());
        verify(otherAdmin, never()).sendMessage(any(Component.class));
    }

    @Test
    void clearsToggleStateOnPlayerQuit() {
        ToggleManager toggleManager = new ToggleManager();
        Player player = mockPlayer("Marko_Nes", true, false);
        ChatDispatcher dispatcher = new ChatDispatcher(List::of, null);
        ChatListener listener = new ChatListener(toggleManager, dispatcher);

        toggleManager.toggle(player.getUniqueId(), ChatChannel.STAFF);
        assertEquals(1, toggleManager.activeCount());

        PlayerQuitEvent quitEvent = mock(PlayerQuitEvent.class);
        when(quitEvent.getPlayer()).thenReturn(player);
        listener.onPlayerQuit(quitEvent);

        assertEquals(Optional.empty(), toggleManager.getChannel(player.getUniqueId()));
        assertEquals(0, toggleManager.activeCount());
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

    private static AsyncChatEvent mockChatEvent(Player player, Component message) {
        AsyncChatEvent event = mock(AsyncChatEvent.class);
        when(event.getPlayer()).thenReturn(player);
        when(event.message()).thenReturn(message);
        return event;
    }
}
