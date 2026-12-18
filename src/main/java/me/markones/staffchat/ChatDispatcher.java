package me.markones.staffchat;

import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Objects;
import java.util.function.Supplier;

public final class ChatDispatcher {

    private final Supplier<? extends Collection<? extends CommandSender>> recipientsSupplier;
    private final @Nullable CommandSender consoleSender;

    public ChatDispatcher(
            @NotNull Supplier<? extends Collection<? extends CommandSender>> recipientsSupplier,
            @Nullable CommandSender consoleSender
    ) {
        this.recipientsSupplier = Objects.requireNonNull(recipientsSupplier, "recipientsSupplier");
        this.consoleSender = consoleSender;
    }

    public int dispatch(@NotNull ChatChannel channel, @NotNull String senderName, @NotNull Component message) {
        Objects.requireNonNull(channel, "channel");
        Objects.requireNonNull(senderName, "senderName");
        Objects.requireNonNull(message, "message");

        Component formatted = channel.formatMessage(senderName, message);
        String requiredPermission = channel.permission();

        int delivered = 0;
        for (CommandSender recipient : this.recipientsSupplier.get()) {
            if (recipient != null && recipient.hasPermission(requiredPermission)) {
                recipient.sendMessage(formatted);
                delivered++;
            }
        }

        if (this.consoleSender != null) {
            this.consoleSender.sendMessage(formatted);
        }

        return delivered;
    }
}
