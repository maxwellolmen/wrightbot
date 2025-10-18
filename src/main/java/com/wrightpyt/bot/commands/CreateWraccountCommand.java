package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.auth.AccountManager;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.sql.SQLException;

public class CreateWraccountCommand extends Command {

    public CreateWraccountCommand() {
        super("Owner");
    }

    @Override
    public String invoke() {
        return "createwraccount";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        event.getMessage().delete().queue();

        if (args.length < 2) {
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Usage: !createwraccount <username> <password>", 10);
            return;
        }

        try {
            AccountManager.signup(args[0], args[1]);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        WrightBot.sendExpire(event.getChannel().asTextChannel(), "Created Wradmin account with username \"" + args[0] + "\".", 10);

        WrightBot.socketManager.removeUser(args[0]);
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " created a new Wradmin account.";
    }
}
