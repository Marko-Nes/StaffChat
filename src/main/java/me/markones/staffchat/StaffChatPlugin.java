package me.markones.staffchat;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Level;

public final class StaffChatPlugin extends JavaPlugin {

    private static final String MESSAGES_FILE = "messages.yml";

    private final AtomicReference<MessagesConfig> messagesConfig = new AtomicReference<>(MessagesConfig.defaults());
    private ToggleManager toggleManager;

    @Override
    public void onEnable() {
        this.loadMessages();

        this.toggleManager = new ToggleManager();
        ChatDispatcher dispatcher = new ChatDispatcher(
                () -> this.getServer().getOnlinePlayers(),
                this.getServer().getConsoleSender(),
                this.messagesConfig::get
        );

        PluginManager pluginManager = this.getServer().getPluginManager();
        registerPermission(pluginManager, ChatChannel.STAFF.permission(), "Allows access to Staff Chat");
        registerPermission(pluginManager, ChatChannel.ADMIN.permission(), "Allows access to Admin Chat");
        registerPermission(pluginManager, ReloadCommand.PERMISSION, "Allows reloading StaffChat messages.yml");

        pluginManager.registerEvents(new ChatListener(this.toggleManager, dispatcher, this.messagesConfig::get), this);

        ChannelCommand staffCommand = new ChannelCommand(
                ChatChannel.STAFF,
                this.toggleManager,
                dispatcher,
                this.messagesConfig::get
        );
        ChannelCommand adminCommand = new ChannelCommand(
                ChatChannel.ADMIN,
                this.toggleManager,
                dispatcher,
                this.messagesConfig::get
        );
        ReloadCommand reloadCommand = new ReloadCommand(this::loadMessages, this.messagesConfig::get);

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register("staffchat", List.of("sc"), staffCommand);
            commands.register("adminchat", List.of("ac"), adminCommand);
            commands.register("screload", List.of("staffchatreload"), reloadCommand);
        });
    }

    @Override
    public void onDisable() {
        if (this.toggleManager != null) {
            this.toggleManager.clearAll();
        }
    }

    private boolean loadMessages() {
        try {
            File file = new File(this.getDataFolder(), MESSAGES_FILE);
            if (!file.exists()) {
                if (!this.getDataFolder().exists() && !this.getDataFolder().mkdirs()) {
                    this.getLogger().warning("Could not create plugin data folder; using default messages.");
                    return false;
                }
                this.saveResource(MESSAGES_FILE, false);
            }

            YamlConfiguration yaml = new YamlConfiguration();
            yaml.load(file);
            this.messagesConfig.set(MessagesConfig.load(yaml));
            return true;
        } catch (Exception ex) {
            this.getLogger().log(Level.WARNING, "Failed to load " + MESSAGES_FILE + "; keeping previous/default messages.", ex);
            return false;
        }
    }

    private static void registerPermission(PluginManager pluginManager, String node, String description) {
        if (pluginManager.getPermission(node) == null) {
            pluginManager.addPermission(new Permission(node, description, PermissionDefault.OP));
        }
    }
}
