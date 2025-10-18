package com.wrightpyt.bot.listeners;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import com.wrightpyt.bot.commands.*;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.sql.SQLException;
import java.util.Arrays;

public class CommandListener extends ListenerAdapter {

    public static Command[] commands;

    public void loadCommands() {
        commands = new Command[] {
                new AnnounceCommand(),
                new ApproveBanCommand(),
                new ApproveKickCommand(),
                new ClearCommand(),
                // new CreateWraccountCommand(),
                // new DeleteWraccountCommand(),
                new HelpCommand(),
                new LockdownCommand(),
                new PingCommand(),
                new PlayingCommand(),
                new PMCommand(),
                new RedactWarningCommand(),
                new RequestBanCommand(),
                new RequestKickCommand(),
                new RoleCommand(),
                new ScoreCommand(),
                new ServerInfoCommand(),
                new SlowmodeCommand(),
                new StopCommand(),
                new TopCommand(),
                new UploadsCommand(),
                new VetoBanCommand(),
                new VetoKickCommand(),
                new WarnCommand(),
                new WarningListCommand()
        };
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.isFromType(ChannelType.PRIVATE)) return;

        if (event.getAuthor().isSystem() || event.getAuthor().isBot()) {
            if (!event.getMessage().getContentDisplay().startsWith("!")) SQLManager.logMessage(event.getMessage());
            return;
        }

        String raw = event.getMessage().getContentDisplay();

        if (raw.isEmpty()) {
            return;
        }

        try {
            SQLManager.addScore(event.getMember().getUser().getId());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        String beheaded = raw.substring(1);

        if (!raw.startsWith("?")) {
            SQLManager.logMessage(event.getMessage());
            return;
        }

        if (event.getChannel() != WrightBot.getTextChannelByName(event.getGuild(), "bot-commands") && !event.getMember().getRoles().contains(WrightBot.getRoleByName(event.getGuild(), "Staff Team"))) {
            event.getChannel().sendMessage("Please use commands in #bot-commands!").queue();
            return;
        }

        String invoke = beheaded;
        String[] split = null;

        if (beheaded.contains(" ")) {
            split = beheaded.split("\\s+");
            invoke = split[0];
        }

        if (commands == null) {
            loadCommands();
        }

        for (Command command : commands) {
            if (command.invoke().equalsIgnoreCase(invoke)) {
                String[] args = split == null ? new String[0] : Arrays.copyOfRange(split, 1, split.length);

                command.process(event, args);
                return;
            }
        }
    }
}
