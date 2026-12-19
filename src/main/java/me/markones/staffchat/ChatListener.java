package me.markones.staffchat;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

public final class ChatListener implements Listener {

    private final ToggleManager toggleManager;
    private final ChatDispatcher dispatcher;
    private final Supplier<MessagesConfig> messagesSupplier;

    public ChatListener(@NotNull ToggleManager toggleManager, @NotNull ChatDispatcher dispatcher) {
        this(toggleManager, dispatcher, MessagesConfig::defaults);
    }

    public ChatListener(
            @NotNull ToggleManager toggleManager,
            @NotNull ChatDispatcher dispatcher,
            @NotNull Supplier<MessagesConfig> messagesSupplier
    ) {
        this.toggleManager = Objects.requireNonNull(toggleManager, "toggleManager");
        this.dispatcher = Objects.requireNonNull(dispatcher, "dispatcher");
        this.messagesSupplier = Objects.requireNonNull(messagesSupplier, "messagesSupplier");
    }

    @EventHandler(priority = EventPriority.LOW, ignoreCancelled = true)
    public void onAsyncChat(@NotNull AsyncChatEvent event) {
        Player player = event.getPlayer();
        Optional<ChatChannel> channelOpt = this.toggleManager.getChannel(player.getUniqueId());
        if (channelOpt.isEmpty()) {
            return;
        }

        ChatChannel channel = channelOpt.get();
        event.setCancelled(true);

        if (!player.hasPermission(channel.permission())) {
            this.toggleManager.clear(player.getUniqueId());
            player.sendMessage(this.messagesSupplier.get().channel(channel).permissionRevoked());
            return;
        }

        this.dispatcher.dispatch(channel, player.getName(), event.message());
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(@NotNull PlayerQuitEvent event) {
        this.toggleManager.clear(event.getPlayer().getUniqueId());
    }
}
