package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.Warning;
import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.entities.channel.concrete.PrivateChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.function.Consumer;

public class WarnCommand extends Command {

    public WarnCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "warn";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length < 2) {
            event.getChannel().sendMessage("Usage: !warn <mention> <reason>").queue();
            return;
        }

        if (event.getMessage().getMentions().getMembers().size() == 0) {
            event.getChannel().sendMessage("You must mention the user you'd like to warn.").queue();
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 1; i < args.length; i++) {
            if (i != 1) builder.append(" ");

            builder.append(args[i]);
        }

        String reason = builder.toString();

        SQLManager.logWarning(new Warning(event.getMessage().getMentions().getMembers().get(0).getId(), event.getAuthor().getId(), reason));
        event.getChannel().sendMessage("Warned " + event.getMessage().getMentions().getMembers().get(0).getAsMention() + " for '" + reason + "'.").queue();

        List<Member> mentionedUsers = event.getMessage().getMentions().getMembers();
        for (Member member : mentionedUsers) {
            if (!member.getUser().isBot()) {  // Ensure it's not a bot
                member.getUser().openPrivateChannel().queue(new Consumer<PrivateChannel>() {
                    @Override
                    public void accept(PrivateChannel channel) {
                        WrightBot.sendPrivateEmbed(channel, Color.RED, "You've been warned!", "Reason: " + reason, null);
                    }
                });
                break;  // Only process the first mentioned user
            }
        }
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " warned a player.";
    }
}
