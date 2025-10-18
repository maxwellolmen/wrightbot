package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;

public class PMCommand extends Command {

    public PMCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "pm";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length < 2) {
            event.getChannel().sendMessage("Usage: !pm <mention> <message>").queue();
            return;
        }

        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("You have to mention somebody.").queue();
            return;
        }

        User user = event.getMessage().getMentions().getMembers().get(0).getUser();

        StringBuilder builder = new StringBuilder();

        for (int i = 1; i < args.length; i++) {
            if (i != 1) {
                builder.append(" ");
            }

            builder.append(args[i]);
        }

        String msg = builder.toString();

        user.openPrivateChannel().queue(channel -> channel.sendMessage(msg).queue());
        WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.RED, WrightBot.jda.getSelfUser().getName() + "#" + WrightBot.jda.getSelfUser().getDiscriminator(), msg, WrightBot.jda.getSelfUser().getAvatarUrl());
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " sent a PM.";
    }
}
