package me.markones.staffchat;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.function.Supplier;

public final class ChannelCommand implements BasicCommand {

    private final ChatChannel channel;
    private final ToggleManager toggleManager;
    private final ChatDispatcher dispatcher;
    private final Supplier<MessagesConfig> messagesSupplier;

    public ChannelCommand(
            @NotNull ChatChannel channel,
            @NotNull ToggleManager toggleManager,
            @NotNull ChatDispatcher dispatcher
    ) {
        this(channel, toggleManager, dispatcher, MessagesConfig::defaults);
    }

    public ChannelCommand(
            @NotNull ChatChannel channel,
            @NotNull ToggleManager toggleManager,
            @NotNull ChatDispatcher dispatcher,
            @NotNull Supplier<MessagesConfig> messagesSupplier
    ) {
        this.channel = Objects.requireNonNull(channel, "channel");
        this.toggleManager = Objects.requireNonNull(toggleManager, "toggleManager");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.messagesSupplier = Objects.requireNonNull(messagesSupplier, "messagesSupplier");
    }

    @Override
    public void execute(@NotNull CommandSourceStack source, @NotNull String[] args) {
        CommandSender sender = source.getSender();
        MessagesConfig.ChannelMessages messages = this.messagesSupplier.get().channel(this.channel);
        if (!sender.hasPermission(this.channel.permission())) {
            sender.sendMessage(messages.noPermission());
            return;
        }

        String message = args.length == 0 ? "" : String.join(" ", args).trim();
        if (!message.isEmpty()) {
            String senderName = sender instanceof Player player ? player.getName() : "Console";
            this.dispatcher.dispatch(this.channel, senderName, Component.text(message));
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(messages.consoleUsage());
            return;
        }

        ToggleManager.ToggleResult result = this.toggleManager.toggle(player.getUniqueId(), this.channel);
        switch (result) {
            case ENABLED -> player.sendMessage(messages.enabled());
            case DISABLED -> player.sendMessage(messages.disabled());
            case SWITCHED -> player.sendMessage(messages.switched());
        }
    }

    @Override
    public boolean canUse(@NotNull CommandSender sender) {
        return sender.hasPermission(this.channel.permission());
    }

    @Override
    public @Nullable String permission() {
        return this.channel.permission();
    }
}
