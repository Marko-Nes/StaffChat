package me.markones.staffchat;

import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

final class ReloadCommandTest {

    @Test
    void deniesSenderWithoutReloadPermission() {
        AtomicBoolean called = new AtomicBoolean(false);
        ReloadCommand command = new ReloadCommand(() -> {
            called.set(true);
            return true;
        }, MessagesConfig::defaults);

        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(ReloadCommand.PERMISSION)).thenReturn(false);
        CommandSourceStack source = mock(CommandSourceStack.class);
        when(source.getSender()).thenReturn(sender);

        assertEquals("staffchat.reload", command.permission());
        assertFalse(command.canUse(sender));

        command.execute(source, new String[0]);

        assertFalse(called.get());
        verify(sender).sendMessage(MessagesConfig.defaults().reloadNoPermission());
    }

    @Test
    void sendsSuccessOrFailureMessageBasedOnReloadResult() {
        AtomicBoolean shouldSucceed = new AtomicBoolean(true);
        ReloadCommand command = new ReloadCommand(shouldSucceed::get, MessagesConfig::defaults);

        CommandSender sender = mock(CommandSender.class);
        when(sender.hasPermission(ReloadCommand.PERMISSION)).thenReturn(true);
        CommandSourceStack source = mock(CommandSourceStack.class);
        when(source.getSender()).thenReturn(sender);

        assertTrue(command.canUse(sender));

        command.execute(source, new String[0]);
        verify(sender).sendMessage(MessagesConfig.defaults().reloadSuccess());

        shouldSucceed.set(false);
        command.execute(source, new String[0]);
        verify(sender).sendMessage(MessagesConfig.defaults().reloadFailed());
    }
}
