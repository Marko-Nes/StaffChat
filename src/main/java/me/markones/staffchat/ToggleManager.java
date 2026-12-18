package me.markones.staffchat;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

public final class ToggleManager {

    public enum ToggleResult {
        ENABLED,
        DISABLED,
        SWITCHED
    }

    private final ConcurrentHashMap<UUID, ChatChannel> activeChannels = new ConcurrentHashMap<>();

    public @NotNull Optional<ChatChannel> getChannel(@NotNull UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        return Optional.ofNullable(this.activeChannels.get(playerId));
    }

    public @NotNull ToggleResult toggle(@NotNull UUID playerId, @NotNull ChatChannel target) {
        Objects.requireNonNull(playerId, "playerId");
        Objects.requireNonNull(target, "target");

        AtomicReference<ToggleResult> result = new AtomicReference<>();
        this.activeChannels.compute(playerId, (id, current) -> {
            if (current == null) {
                result.set(ToggleResult.ENABLED);
                return target;
            }
            if (current == target) {
                result.set(ToggleResult.DISABLED);
                return null;
            }
            result.set(ToggleResult.SWITCHED);
            return target;
        });
        return result.get();
    }

    public void clear(@NotNull UUID playerId) {
        Objects.requireNonNull(playerId, "playerId");
        this.activeChannels.remove(playerId);
    }

    public void clearAll() {
        this.activeChannels.clear();
    }

    public int activeCount() {
        return this.activeChannels.size();
    }
}
