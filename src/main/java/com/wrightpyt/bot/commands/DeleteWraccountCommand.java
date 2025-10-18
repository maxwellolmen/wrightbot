package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import com.wrightpyt.bot.admin.auth.AccountManager;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.sql.SQLException;

public class DeleteWraccountCommand extends Command {

    public DeleteWraccountCommand() {
        super("Owner");
    }

    @Override
    public String invoke() {
        return "deletewraccount";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        event.getMessage().delete().queue();

        if (args.length < 1) {
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Usage: !deletewraccount <username>", 10);
            return;
        }

        try {
            SQLManager.delete(args[0]);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        WrightBot.sendExpire(event.getChannel().asTextChannel(), "If username \"" + args[0] + "\" existed, it no longer does.", 10);

        WrightBot.socketManager.removeUser(args[0]);
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " created a new Wradmin account.";
    }
}
