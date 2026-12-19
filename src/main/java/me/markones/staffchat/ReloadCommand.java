package me.markones.staffchat;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public final class ReloadCommand implements BasicCommand {

    public static final String PERMISSION = "staffchat.reload";

    private final BooleanSupplier reloadAction;
    private final Supplier<MessagesConfig> messagesSupplier;

    public ReloadCommand(
            @NotNull BooleanSupplier reloadAction,
            @NotNull Supplier<MessagesConfig> messagesSupplier
    ) {
        this.reloadAction = Objects.requireNonNull(reloadAction, "reloadAction");
        this.messagesSupplier = Objects.requireNonNull(messagesSupplier, "messagesSupplier");
    }

    @Override
    public void execute(@NotNull CommandSourceStack source, @NotNull String[] args) {
        CommandSender sender = source.getSender();
        MessagesConfig messages = this.messagesSupplier.get();
        if (!sender.hasPermission(PERMISSION)) {
            sender.sendMessage(messages.reloadNoPermission());
            return;
        }

        if (this.reloadAction.getAsBoolean()) {
            sender.sendMessage(this.messagesSupplier.get().reloadSuccess());
        } else {
            sender.sendMessage(messages.reloadFailed());
        }
    }

    @Override
    public boolean canUse(@NotNull CommandSender sender) {
        return sender.hasPermission(PERMISSION);
    }

    @Override
    public @Nullable String permission() {
        return PERMISSION;
    }
}
