package me.markones.staffchat;

import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;

import java.util.List;

public final class StaffChatPlugin extends JavaPlugin {

    private ToggleManager toggleManager;

    @Override
    public void onEnable() {
        this.toggleManager = new ToggleManager();
        ChatDispatcher dispatcher = new ChatDispatcher(
                () -> this.getServer().getOnlinePlayers(),
                this.getServer().getConsoleSender()
        );

        PluginManager pluginManager = this.getServer().getPluginManager();
        registerPermission(pluginManager, ChatChannel.STAFF.permission(), "Allows access to Staff Chat");
        registerPermission(pluginManager, ChatChannel.ADMIN.permission(), "Allows access to Admin Chat");

        pluginManager.registerEvents(new ChatListener(this.toggleManager, dispatcher), this);

        ChannelCommand staffCommand = new ChannelCommand(ChatChannel.STAFF, this.toggleManager, dispatcher);
        ChannelCommand adminCommand = new ChannelCommand(ChatChannel.ADMIN, this.toggleManager, dispatcher);

        this.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS, event -> {
            Commands commands = event.registrar();
            commands.register("staffchat", List.of("sc"), staffCommand);
            commands.register("adminchat", List.of("ac"), adminCommand);
        });
    }

    @Override
    public void onDisable() {
        if (this.toggleManager != null) {
            this.toggleManager.clearAll();
        }
    }

    private static void registerPermission(PluginManager pluginManager, String node, String description) {
        if (pluginManager.getPermission(node) == null) {
            pluginManager.addPermission(new Permission(node, description, PermissionDefault.OP));
        }
    }
}
