package me.markones.staffchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public enum ChatChannel {
    STAFF("staffchat.staff", "staff", "STAFFCHAT", "Staff Chat", "/sc", NamedTextColor.RED),
    ADMIN("staffchat.admin", "admin", "ADMINCHAT", "Admin Chat", "/ac", NamedTextColor.DARK_RED);

    private static final class Tokens {
        private static final Component SEPARATOR = Component.text(" \u00BB ", NamedTextColor.DARK_GRAY);
        private static final Component COLON = Component.text(": ", NamedTextColor.GRAY);
    }

    private final String permission;
    private final String configKey;
    private final String displayName;
    private final String primaryCommand;
    private final Component prefix;
    private final Component enabledMessage;
    private final Component disabledMessage;
    private final Component switchedMessage;
    private final Component permissionRevokedMessage;
    private final Component noPermissionMessage;
    private final Component consoleUsageMessage;

    ChatChannel(
            String permission,
            String configKey,
            String prefixText,
            String displayName,
            String primaryCommand,
            NamedTextColor prefixColor
    ) {
        this.permission = permission;
        this.configKey = configKey;
        this.displayName = displayName;
        this.primaryCommand = primaryCommand;
        this.prefix = Component.text(prefixText, prefixColor, TextDecoration.BOLD);

        this.enabledMessage = statusLine(
                Component.text("You are now sending messages in " + displayName + ". ", NamedTextColor.GREEN)
                        .append(Component.text("(Use " + primaryCommand + " again to return to public chat)", NamedTextColor.GRAY))
        );
        this.disabledMessage = statusLine(
                Component.text("You have left " + displayName + " and returned to public chat.", NamedTextColor.YELLOW)
        );
        this.switchedMessage = statusLine(
                Component.text("Switched to " + displayName + ". ", NamedTextColor.GREEN)
                        .append(Component.text("(Use " + primaryCommand + " again to return to public chat)", NamedTextColor.GRAY))
        );
        this.permissionRevokedMessage = statusLine(
                Component.text("Your " + displayName + " permission was removed, so " + displayName + " has been disabled.", NamedTextColor.RED)
        );
        this.noPermissionMessage = statusLine(
                Component.text("You do not have permission to use " + displayName + ".", NamedTextColor.RED)
        );
        this.consoleUsageMessage = statusLine(
                Component.text("Console cannot toggle chat. Use " + primaryCommand + " <message> instead.", NamedTextColor.YELLOW)
        );
    }

    private Component statusLine(Component body) {
        return Component.empty()
                .append(this.prefix)
                .append(Tokens.SEPARATOR)
                .append(body);
    }

    public @NotNull String permission() {
        return this.permission;
    }

    public @NotNull String configKey() {
        return this.configKey;
    }

    public @NotNull String displayName() {
        return this.displayName;
    }

    public @NotNull String primaryCommand() {
        return this.primaryCommand;
    }

    public @NotNull Component prefix() {
        return this.prefix;
    }

    public @NotNull Component enabledMessage() {
        return this.enabledMessage;
    }

    public @NotNull Component disabledMessage() {
        return this.disabledMessage;
    }

    public @NotNull Component switchedMessage() {
        return this.switchedMessage;
    }

    public @NotNull Component permissionRevokedMessage() {
        return this.permissionRevokedMessage;
    }

    public @NotNull Component noPermissionMessage() {
        return this.noPermissionMessage;
    }

    public @NotNull Component consoleUsageMessage() {
        return this.consoleUsageMessage;
    }

    public @NotNull Component formatMessage(@NotNull String senderName, @NotNull Component message) {
        Objects.requireNonNull(senderName, "senderName");
        Objects.requireNonNull(message, "message");
        return Component.empty()
                .append(this.prefix)
                .append(Tokens.SEPARATOR)
                .append(Component.text(senderName, NamedTextColor.WHITE))
                .append(Tokens.COLON)
                .append(message.colorIfAbsent(NamedTextColor.WHITE));
    }
}
