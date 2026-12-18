package me.markones.staffchat;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

final class ToggleManagerTest {

    @Test
    void toggleEnablesThenDisablesSameChannel() {
        ToggleManager manager = new ToggleManager();
        UUID playerId = UUID.randomUUID();

        assertEquals(Optional.empty(), manager.getChannel(playerId));
        assertEquals(0, manager.activeCount());

        assertEquals(ToggleManager.ToggleResult.ENABLED, manager.toggle(playerId, ChatChannel.STAFF));
        assertEquals(Optional.of(ChatChannel.STAFF), manager.getChannel(playerId));
        assertEquals(1, manager.activeCount());

        assertEquals(ToggleManager.ToggleResult.DISABLED, manager.toggle(playerId, ChatChannel.STAFF));
        assertEquals(Optional.empty(), manager.getChannel(playerId));
        assertEquals(0, manager.activeCount());
    }

    @Test
    void toggleSwitchesBetweenChannelsAtomically() {
        ToggleManager manager = new ToggleManager();
        UUID playerId = UUID.randomUUID();

        assertEquals(ToggleManager.ToggleResult.ENABLED, manager.toggle(playerId, ChatChannel.STAFF));
        assertEquals(ToggleManager.ToggleResult.SWITCHED, manager.toggle(playerId, ChatChannel.ADMIN));
        assertEquals(Optional.of(ChatChannel.ADMIN), manager.getChannel(playerId));
        assertEquals(1, manager.activeCount());
    }

    @Test
    void clearAndClearAllRemoveEntries() {
        ToggleManager manager = new ToggleManager();
        UUID p1 = UUID.randomUUID();
        UUID p2 = UUID.randomUUID();

        manager.toggle(p1, ChatChannel.STAFF);
        manager.toggle(p2, ChatChannel.ADMIN);
        assertEquals(2, manager.activeCount());

        manager.clear(p1);
        assertEquals(Optional.empty(), manager.getChannel(p1));
        assertEquals(Optional.of(ChatChannel.ADMIN), manager.getChannel(p2));
        assertEquals(1, manager.activeCount());

        manager.clearAll();
        assertEquals(0, manager.activeCount());
        assertEquals(Optional.empty(), manager.getChannel(p2));
    }
}
