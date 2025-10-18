package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;

public class ServerInfoCommand extends Command {

    @Override
    public String invoke() {
        return "serverinfo";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (!event.getMember().getRoles().contains(WrightBot.getRoleByName(event.getGuild(), "Staff Team"))) {
            event.getChannel().sendMessage("You do not have permission to use this command.").queue();
            return;
        }

        System.out.println("Outputting message...");
        System.out.println("ChannelId: " + event.getChannel().getName());
        EmbedBuilder embed = new EmbedBuilder();
        embed.setColor(Color.GREEN);
        embed.setTitle("Server Info:");
        embed.setDescription(
                "**Total Server Users:** " + event.getGuild().getMemberCount() +
                        "\n**Server Response Time:** " + event.getAuthor().getJDA().getGatewayPing() + "ms" +
                        "\n**Text Channels:** " + event.getAuthor().getJDA().getTextChannels().size() +
                        "\n**Voice Channels:** " + event.getAuthor().getJDA().getVoiceChannels().size() +
                        "\n**Channel Categories:** " + event.getAuthor().getJDA().getCategories().size() +
                        "\n**Total Roles:** " + event.getAuthor().getJDA().getRoles().size());
        embed.setFooter("©WrightP 2022", event.getGuild().getIconUrl());
        event.getChannel().sendMessageEmbeds(embed.build()).queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " inquired about the server's information.";
    }
}
