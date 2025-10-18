package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class AnnounceCommand extends Command {

    public AnnounceCommand() {
        super("Owner");
    }

    @Override
    public String invoke() {
        return "announce";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        event.getMessage().delete().queue();

        if (args.length < 2) {
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Usage: !announce <#channel> <message>", 10);
            return;
        }

        String name = args[0];
        StringBuilder builder = new StringBuilder();

        for (int i = 1; i < args.length; i++) {
            if (i != 1) builder.append(" ");

            builder.append(args[i]);
        }

        String message = builder.toString();

        TextChannel channel = null;
        if (!event.getMessage().getMentions().getChannels().isEmpty()) {
            channel = event.getMessage().getMentions().getChannels(TextChannel.class).get(0);
        }

        if (channel == null) {
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Text channel not found.", 5);
            return;
        }

        channel.sendMessage(message).queue();
        // WrightBot.sendAnnouncement(channel, message, event.getAuthor().getName());
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " pushed out an announcement.";
    }
}
