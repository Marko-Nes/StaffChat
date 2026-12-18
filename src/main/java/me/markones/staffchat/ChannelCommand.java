package me.markones.staffchat;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import net.kyori.adventure.text.Component;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class ChannelCommand implements BasicCommand {

    private final ChatChannel channel;
    private final ToggleManager toggleManager;
    private final ChatDispatcher dispatcher;

    public ChannelCommand(
            @NotNull ChatChannel channel,
            @NotNull ToggleManager toggleManager,
            @NotNull ChatDispatcher dispatcher
    ) {
        this.channel = Objects.requireNonNull(channel, "channel");
        this.toggleManager = Objects.requireNonNull(toggleManager, "toggleManager");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
    }

    @Override
    public void execute(@NotNull CommandSourceStack source, @NotNull String[] args) {
        CommandSender sender = source.getSender();
        if (!sender.hasPermission(this.channel.permission())) {
            sender.sendMessage(this.channel.noPermissionMessage());
            return;
        }

        String message = args.length == 0 ? "" : String.join(" ", args).trim();
        if (!message.isEmpty()) {
            String senderName = sender instanceof Player player ? player.getName() : "Console";
            this.dispatcher.dispatch(this.channel, senderName, Component.text(message));
            return;
        }

        if (!(sender instanceof Player player)) {
            sender.sendMessage(this.channel.consoleUsageMessage());
            return;
        }

        ToggleManager.ToggleResult result = this.toggleManager.toggle(player.getUniqueId(), this.channel);
        switch (result) {
            case ENABLED -> player.sendMessage(this.channel.enabledMessage());
            case DISABLED -> player.sendMessage(this.channel.disabledMessage());
            case SWITCHED -> player.sendMessage(this.channel.switchedMessage());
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
