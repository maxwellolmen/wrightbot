package com.wrightpyt.bot.commands;

import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class TimeoutCommand extends Command {

    @Override
    public String invoke() {
        return "timeout";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " gave a timeout.";
    }
}
