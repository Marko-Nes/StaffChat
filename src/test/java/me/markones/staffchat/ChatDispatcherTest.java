package me.markones.staffchat;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

final class ChatDispatcherTest {

    @Test
    void deliversStaffMessageOnlyToStaffPermissionHoldersAndConsole() {
        CommandSender staff = mockSender("StaffMod", true, false);
        CommandSender admin = mockSender("AdminOnly", false, true);
        CommandSender regular = mockSender("Regular", false, false);
        CommandSender console = mock(CommandSender.class);

        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(staff, admin, regular), console);
        int delivered = dispatcher.dispatch(ChatChannel.STAFF, "StaffMod", Component.text("check player"));

        assertEquals(1, delivered);

        ArgumentCaptor<Component> staffCaptor = ArgumentCaptor.forClass(Component.class);
        ArgumentCaptor<Component> consoleCaptor = ArgumentCaptor.forClass(Component.class);
        verify(staff).sendMessage(staffCaptor.capture());
        verify(console).sendMessage(consoleCaptor.capture());
        verify(admin, never()).sendMessage(any(Component.class));
        verify(regular, never()).sendMessage(any(Component.class));
        assertSame(staffCaptor.getValue(), consoleCaptor.getValue());
    }

    @Test
    void deliversAdminMessageOnlyToAdminPermissionHoldersAndConsole() {
        CommandSender staff = mockSender("StaffMod", true, false);
        CommandSender admin = mockSender("AdminOnly", false, true);
        CommandSender regular = mockSender("Regular", false, false);
        CommandSender console = mock(CommandSender.class);

        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(staff, admin, regular), console);
        int delivered = dispatcher.dispatch(ChatChannel.ADMIN, "AdminOnly", Component.text("server restart"));

        assertEquals(1, delivered);
        verify(admin).sendMessage(any(Component.class));
        verify(console).sendMessage(any(Component.class));
        verify(staff, never()).sendMessage(any(Component.class));
        verify(regular, never()).sendMessage(any(Component.class));
    }

    @Test
    void reusesSingleFormattedComponentAcrossAllRecipients() {
        CommandSender staff1 = mockSender("Staff1", true, false);
        CommandSender staff2 = mockSender("Staff2", true, false);
        CommandSender console = mock(CommandSender.class);

        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(staff1, staff2), console);
        int delivered = dispatcher.dispatch(ChatChannel.STAFF, "Staff1", Component.text("hello"));

        assertEquals(2, delivered);
        ArgumentCaptor<Component> c1 = ArgumentCaptor.forClass(Component.class);
        ArgumentCaptor<Component> c2 = ArgumentCaptor.forClass(Component.class);
        verify(staff1).sendMessage(c1.capture());
        verify(staff2).sendMessage(c2.capture());
        assertSame(c1.getValue(), c2.getValue());
    }

    @Test
    void handlesNullConsoleGracefully() {
        CommandSender staff = mockSender("Staff1", true, false);
        ChatDispatcher dispatcher = new ChatDispatcher(() -> List.of(staff), null);

        int delivered = dispatcher.dispatch(ChatChannel.STAFF, "Staff1", Component.text("no console"));

        assertEquals(1, delivered);
        verify(staff).sendMessage(any(Component.class));
    }

    private static CommandSender mockSender(String name, boolean hasStaff, boolean hasAdmin) {
        CommandSender sender = mock(CommandSender.class);
        when(sender.getName()).thenReturn(name);
        when(sender.hasPermission("staffchat.staff")).thenReturn(hasStaff);
        when(sender.hasPermission("staffchat.admin")).thenReturn(hasAdmin);
        return sender;
    }
}
