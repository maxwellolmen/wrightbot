package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.io.IOException;
import java.sql.SQLException;

public class StopCommand extends Command {

    public StopCommand() {
        super("Owner");
    }

    @Override
    public String invoke() {
        return "stop";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        event.getChannel().sendMessage("Time to commit die... (WrightBot is shutting down)").complete();

        WrightBot.stop();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return null;
    }
}
