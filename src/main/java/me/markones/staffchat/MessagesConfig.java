package me.markones.staffchat;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.configuration.file.YamlConfiguration;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public final class MessagesConfig {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    private static final String DEFAULT_FORMAT =
            "<prefix><dark_gray> \u00BB </dark_gray><white><player></white><gray>: </gray><white><message></white>";
    private static final String DEFAULT_RELOAD_SUCCESS =
            "<red><bold>STAFFCHAT</bold></red><dark_gray> \u00BB </dark_gray><green>Reloaded messages.yml successfully.</green>";
    private static final String DEFAULT_RELOAD_NO_PERMISSION =
            "<red><bold>STAFFCHAT</bold></red><dark_gray> \u00BB </dark_gray><red>You do not have permission to reload StaffChat.</red>";
    private static final String DEFAULT_RELOAD_FAILED =
            "<red><bold>STAFFCHAT</bold></red><dark_gray> \u00BB </dark_gray><red>Failed to reload messages.yml. Check console for details.</red>";

    private static final MessagesConfig DEFAULTS = new MessagesConfig(
            ChannelMessages.defaultFor(ChatChannel.STAFF),
            ChannelMessages.defaultFor(ChatChannel.ADMIN),
            MINI_MESSAGE.deserialize(DEFAULT_RELOAD_SUCCESS),
            MINI_MESSAGE.deserialize(DEFAULT_RELOAD_NO_PERMISSION),
            MINI_MESSAGE.deserialize(DEFAULT_RELOAD_FAILED)
    );

    public record ChannelMessages(
            @NotNull ChatChannel channel,
            @NotNull Component prefix,
            @NotNull String formatTemplate,
            @NotNull Component enabled,
            @NotNull Component disabled,
            @NotNull Component switched,
            @NotNull Component permissionRevoked,
            @NotNull Component noPermission,
            @NotNull Component consoleUsage
    ) {
        public @NotNull Component formatMessage(@NotNull String senderName, @NotNull Component message) {
            Objects.requireNonNull(senderName, "senderName");
            Objects.requireNonNull(message, "message");
            try {
                TagResolver resolver = TagResolver.resolver(
                        Placeholder.component("prefix", this.prefix),
                        Placeholder.unparsed("player", senderName),
                        Placeholder.component("message", message)
                );
                return MINI_MESSAGE.deserialize(this.formatTemplate, resolver);
            } catch (RuntimeException ignored) {
                return this.channel.formatMessage(senderName, message);
            }
        }

        static ChannelMessages defaultFor(@NotNull ChatChannel channel) {
            return new ChannelMessages(
                    channel,
                    channel.prefix(),
                    DEFAULT_FORMAT,
                    channel.enabledMessage(),
                    channel.disabledMessage(),
                    channel.switchedMessage(),
                    channel.permissionRevokedMessage(),
                    channel.noPermissionMessage(),
                    channel.consoleUsageMessage()
            );
        }

        static ChannelMessages fromYaml(@NotNull YamlConfiguration yaml, @NotNull ChatChannel channel) {
            ChannelMessages defaults = defaultFor(channel);
            String base = channel.configKey() + ".";

            String prefixRaw = readString(yaml, base + "prefix");
            Component prefix = prefixRaw != null ? parseSafe(prefixRaw, defaults.prefix) : defaults.prefix;
            TagResolver prefixResolver = Placeholder.component("prefix", prefix);

            String formatRaw = readString(yaml, base + "format");
            String formatTemplate = formatRaw != null ? formatRaw : defaults.formatTemplate;

            return new ChannelMessages(
                    channel,
                    prefix,
                    formatTemplate,
                    parseWithPrefix(yaml, base + "enabled", prefixResolver, defaults.enabled),
                    parseWithPrefix(yaml, base + "disabled", prefixResolver, defaults.disabled),
                    parseWithPrefix(yaml, base + "switched", prefixResolver, defaults.switched),
                    parseWithPrefix(yaml, base + "permission-revoked", prefixResolver, defaults.permissionRevoked),
                    parseWithPrefix(yaml, base + "no-permission", prefixResolver, defaults.noPermission),
                    parseWithPrefix(yaml, base + "console-usage", prefixResolver, defaults.consoleUsage)
            );
        }
    }

    private final ChannelMessages staff;
    private final ChannelMessages admin;
    private final Component reloadSuccess;
    private final Component reloadNoPermission;
    private final Component reloadFailed;

    private MessagesConfig(
            ChannelMessages staff,
            ChannelMessages admin,
            Component reloadSuccess,
            Component reloadNoPermission,
            Component reloadFailed
    ) {
        this.staff = staff;
        this.admin = admin;
        this.reloadSuccess = reloadSuccess;
        this.reloadNoPermission = reloadNoPermission;
        this.reloadFailed = reloadFailed;
    }

    public static @NotNull MessagesConfig defaults() {
        return DEFAULTS;
    }

    public static @NotNull MessagesConfig load(@NotNull YamlConfiguration yaml) {
        Objects.requireNonNull(yaml, "yaml");
        ChannelMessages staff = ChannelMessages.fromYaml(yaml, ChatChannel.STAFF);
        ChannelMessages admin = ChannelMessages.fromYaml(yaml, ChatChannel.ADMIN);

        Component reloadSuccess = parseOptional(yaml, "reload.success", DEFAULTS.reloadSuccess);
        Component reloadNoPermission = parseOptional(yaml, "reload.no-permission", DEFAULTS.reloadNoPermission);
        Component reloadFailed = parseOptional(yaml, "reload.failed", DEFAULTS.reloadFailed);

        return new MessagesConfig(staff, admin, reloadSuccess, reloadNoPermission, reloadFailed);
    }

    public @NotNull ChannelMessages channel(@NotNull ChatChannel channel) {
        Objects.requireNonNull(channel, "channel");
        return channel == ChatChannel.STAFF ? this.staff : this.admin;
    }

    public @NotNull Component reloadSuccess() {
        return this.reloadSuccess;
    }

    public @NotNull Component reloadNoPermission() {
        return this.reloadNoPermission;
    }

    public @NotNull Component reloadFailed() {
        return this.reloadFailed;
    }

    private static @Nullable String readString(YamlConfiguration yaml, String path) {
        if (!yaml.contains(path)) {
            return null;
        }
        String value = yaml.getString(path);
        return value == null || value.isBlank() ? null : value;
    }

    private static Component parseOptional(YamlConfiguration yaml, String path, Component fallback) {
        String raw = readString(yaml, path);
        return raw != null ? parseSafe(raw, fallback) : fallback;
    }

    private static Component parseWithPrefix(
            YamlConfiguration yaml,
            String path,
            TagResolver prefixResolver,
            Component fallback
    ) {
        String raw = readString(yaml, path);
        if (raw == null) {
            return fallback;
        }
        try {
            return MINI_MESSAGE.deserialize(raw, prefixResolver);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }

    private static Component parseSafe(String raw, Component fallback) {
        try {
            return MINI_MESSAGE.deserialize(raw);
        } catch (RuntimeException ignored) {
            return fallback;
        }
    }
}
