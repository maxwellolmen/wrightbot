package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class UploadsCommand extends Command {

    @Override
    public String invoke() {
        return "uploads";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        boolean result = WrightBot.toggleRole(event.getGuild(), event.getMember(), "#uploads");

        event.getChannel().sendMessage(result ? "You will now receive notifications for #uploads." :
                "You will no longer receive notifications for #uploads.").queue();

        // TODO: pls make green embed when toggled on, red embed when toggled off - thx
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " toggled their uploads role.";
    }
}
