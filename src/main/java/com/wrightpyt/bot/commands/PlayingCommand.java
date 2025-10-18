package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.entities.Activity;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class PlayingCommand extends Command {

    public PlayingCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "playing";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length == 0) {
            event.getChannel().sendMessage("Usage: !playing <message>").queue();
            return;
        }

        String playing = event.getMessage().getContentRaw().substring(9);

        SQLManager.saveStringSetting("playing", playing);
        WrightBot.jda.getPresence().setActivity(Activity.playing(playing));

        event.getChannel().sendMessage("Set playing message to: '" + playing + "'").queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " changed the playing message.";
    }
}
