package cn.liuxingyu.liuparticles.manager;

import cn.liuxingyu.liuparticles.LiuParticles;
import cn.liuxingyu.liuparticles.internal.ParticleService;
import cn.liuxingyu.liuparticles.command.AddCommandModule;
import cn.liuxingyu.liuparticles.command.CommandModule;
import cn.liuxingyu.liuparticles.command.CommandModuleSecondary;
import cn.liuxingyu.liuparticles.command.DataCommandModule;
import cn.liuxingyu.liuparticles.command.DefaultCommandModule;
import cn.liuxingyu.liuparticles.command.EditCommandModule;
import cn.liuxingyu.liuparticles.command.EffectsCommandModule;
import cn.liuxingyu.liuparticles.command.FixedCommandModule;
import cn.liuxingyu.liuparticles.command.GUICommandModule;
import cn.liuxingyu.liuparticles.command.GroupCommandModule;
import cn.liuxingyu.liuparticles.command.HelpCommandModule;
import cn.liuxingyu.liuparticles.command.ListCommandModule;
import cn.liuxingyu.liuparticles.command.OtherCommandModule;
import cn.liuxingyu.liuparticles.command.ReloadCommandModule;
import cn.liuxingyu.liuparticles.command.RemoveCommandModule;
import cn.liuxingyu.liuparticles.command.ResetCommandModule;
import cn.liuxingyu.liuparticles.command.StylesCommandModule;
import cn.liuxingyu.liuparticles.command.ToggleCommandModule;
import cn.liuxingyu.liuparticles.command.UseCommandModule;
import cn.liuxingyu.liuparticles.command.VersionCommandModule;
import cn.liuxingyu.liuparticles.command.WorldsCommandModule;
import cn.liuxingyu.liuparticles.particles.PPlayer;
import cn.liuxingyu.liuparticles.util.ParticleUtils;
import dev.rosewood.rosegarden.RosePlugin;
import dev.rosewood.rosegarden.hook.PlaceholderAPIHook;
import dev.rosewood.rosegarden.manager.Manager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.minecart.CommandMinecart;

public class CommandManager extends Manager implements CommandExecutor, TabCompleter {

    /**
     * A list of all commands
     */
    private List<CommandModule> commands;
    private CommandModuleSecondary ppoCommand;

    public CommandManager(RosePlugin playerParticles) {
        super(playerParticles);

        PluginCommand pp = playerParticles.getCommand("pp");
        PluginCommand ppo = playerParticles.getCommand("ppo");

        if (pp == null || ppo == null) {
            Bukkit.getPluginManager().disablePlugin(playerParticles);
            return;
        }

        pp.setTabCompleter(this);
        pp.setExecutor(this);
        ppo.setTabCompleter(this);
        ppo.setExecutor(this);
    }

    @Override
    public void reload() {
        this.commands = new ArrayList<CommandModule>() {{
            this.add(new AddCommandModule());
            this.add(new DataCommandModule());
            this.add(new DefaultCommandModule());
            this.add(new EditCommandModule());
            this.add(new EffectsCommandModule());
            this.add(new FixedCommandModule());
            this.add(new GroupCommandModule());
            this.add(new GUICommandModule());
            this.add(new HelpCommandModule());
            this.add(new ListCommandModule());
            this.add(new ReloadCommandModule());
            this.add(new RemoveCommandModule());
            this.add(new ResetCommandModule());
            this.add(new StylesCommandModule());
            this.add(new ToggleCommandModule());
            this.add(new UseCommandModule());
            this.add(new VersionCommandModule());
            this.add(new WorldsCommandModule());
        }};

        this.ppoCommand = new OtherCommandModule();
    }

    @Override
    public void disable() {

    }

    /**
     * Finds a matching CommandModule by its name
     * 
     * @param commandName The command name
     * @return The found CommandModule, otherwise null
     */
    public CommandModule findMatchingCommand(String commandName) {
        for (CommandModule commandModule : this.commands)
            if (commandModule.getName().equalsIgnoreCase(commandName)) 
                return commandModule;
        return null;
    }

    /**
     * Get a list of all available commands
     * 
     * @return A List of all CommandModules registered
     */
    public List<CommandModule> getCommands() {
        return this.commands;
    }

    /**
     * Get all available command names
     * 
     * @return All available command names
     */
    public List<String> getCommandNames() {
        List<String> commandNames = new ArrayList<>();
        for (CommandModule cmd : this.commands)
            commandNames.add(cmd.getName());
        return commandNames;
    }

    /**
     * Called when a player executes a LiuParticles command
     * Checks what LiuParticles command it is and calls the corresponding module
     * 
     * @param sender Who executed the command
     * @param cmd The command
     * @param label The command label
     * @param args The arguments following the command
     * @return true
     */
    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        LocaleManager localeManager = LiuParticles.getInstance().getManager(LocaleManager.class);

        if (cmd.getName().equalsIgnoreCase("pp")) {
            String commandName = args.length > 0 ? args[0] : "";
            CommandModule commandModule = this.findMatchingCommand(commandName);
            if (commandModule == null) {
                sender.sendMessage(localeManager.getLocaleMessage("command-error-unknown"));
                return true;
            }

            this.rosePlugin.getScheduler().runTaskAsync(() -> {
                String[] cmdArgs = args.length > 1 ? Arrays.copyOfRange(args, 1, args.length) : new String[0];

                if (!commandModule.canConsoleExecute()) {
                    if (!(sender instanceof Player)) {
                        sender.sendMessage(ChatColor.RED + "此命令仅限玩家使用。");
                        return;
                    }
                } else if (sender instanceof ConsoleCommandSender || sender instanceof BlockCommandSender || sender instanceof CommandMinecart) {
                    commandModule.onCommandExecute(ParticleService.getInstance().getConsolePPlayer(), cmdArgs);
                    return;
                }

                Player p = (Player) sender;

                this.rosePlugin.getManager(DataManager.class).getPPlayer(p.getUniqueId(), (pplayer) -> {
                    PermissionManager permissionManager = LiuParticles.getInstance().getManager(PermissionManager.class);
                    if (commandModule.requiresEffectsAndStyles() && (permissionManager.getEffectsUserHasPermissionFor(pplayer).isEmpty() || permissionManager.getStylesUserHasPermissionFor(pplayer).isEmpty())) {
                        localeManager.sendMessage(pplayer, "command-error-missing-effects-or-styles");
                    } else {
                        commandModule.onCommandExecute(pplayer, cmdArgs);
                    }
                });
            });

            return true;
        } else if (cmd.getName().equalsIgnoreCase("ppo")) {
            // Replace placeholders if somebody tried to use them
            Player player = sender instanceof Player ? (Player) sender : null;
            for (int i = 0; i < args.length; i++)
                if (args[i].startsWith("%"))
                    args[i] = PlaceholderAPIHook.applyPlaceholders(player, args[i]);

            // Replace selectors if from command blocks
            if ((sender instanceof BlockCommandSender || sender instanceof CommandMinecart) && args.length > 0 && args[0].startsWith("@")) {
                String selector = args[0];
                try {
                    List<Entity> selectedEntities = Bukkit.selectEntities(sender, selector);
                    if (selectedEntities.isEmpty()) {
                        sender.sendMessage("选择器未找到实体：'" + selector + "'");
                        return true;
                    }

                    if (selectedEntities.size() > 1) {
                        sender.sendMessage("选择器匹配到多个实体，请只选择一名玩家：'" + selector + "'");
                        return true;
                    }

                    Entity entity = selectedEntities.get(0);
                    if (!(entity instanceof Player)) {
                        sender.sendMessage("实体 '" + entity.getName() + "' 不是玩家");
                        return true;
                    }

                    args[0] = entity.getName();
                } catch (IllegalArgumentException e) {
                    sender.sendMessage("无效的玩家选择器：'" + selector + "'");
                    return true;
                }
            }

            // Run the /ppo command
            this.rosePlugin.getScheduler().runTask(() -> this.ppoCommand.onCommandExecute(sender, args));
        }
        
        return true;
    }

    /**
     * Activated when a user pushes tab in chat prefixed with /pp
     * 
     * @param sender The sender that hit tab, should always be a player
     * @param cmd The command the player is executing
     * @param alias The possible alias for the command
     * @param args All arguments following the command
     * @return A list of commands available to the sender
     */
    @Override
    public List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if (cmd.getName().equalsIgnoreCase("pp")) {
            PPlayer pplayer;
            if (sender instanceof Player && !ParticleUtils.getTargetBlock((Player) sender).getType().name().contains("COMMAND_BLOCK")) {
                pplayer = ParticleService.getInstance().getPPlayer(sender);
            } else {
                pplayer = ParticleService.getInstance().getConsolePPlayer();
            }

            if (pplayer == null)
                return new ArrayList<>();
            
            if (args.length <= 1) {
                CommandModule commandModule = this.findMatchingCommand(""); // Get the default command module
                return commandModule.onTabComplete(pplayer, args);
            } else {
                CommandModule commandModule = this.findMatchingCommand(args[0]);
                if (commandModule != null) {
                    if (pplayer.getPlayer() == null && !commandModule.canConsoleExecute())
                        return new ArrayList<>();

                    String[] cmdArgs = Arrays.copyOfRange(args, 1, args.length);
                    return commandModule.onTabComplete(pplayer, cmdArgs);
                }
            }
        } else if (cmd.getName().equalsIgnoreCase("ppo")) {
            return this.ppoCommand.onTabComplete(sender, args);
        }
        
        return new ArrayList<>();
    }
}
