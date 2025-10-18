package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class PingCommand extends Command {

    @Override
    public String invoke() {
        return "ping";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        event.getChannel().sendMessage("Pong! " + WrightBot.jda.getGatewayPing() + "ms").queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " pinged.";
    }
}
