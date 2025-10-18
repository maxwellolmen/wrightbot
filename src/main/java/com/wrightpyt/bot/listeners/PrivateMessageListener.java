package com.wrightpyt.bot.listeners;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import com.wrightpyt.bot.admin.auth.AccountManager;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.ChannelType;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;
import java.sql.SQLException;

public class PrivateMessageListener extends ListenerAdapter {

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        // Check if it's a private message and not from a bot
        if (!event.getChannelType().equals(ChannelType.PRIVATE) || event.getAuthor().isBot()) return;

        // Uncomment this if you want to notify specific users (rewritten for JDA 5.x)
        /*
        WrightBot.jda.retrieveUserById("147516950115778560").queue(user ->
            user.openPrivateChannel().queue(channel ->
                WrightBot.sendPrivateEmbed(channel, Color.RED,
                    event.getAuthor().getName() + "#" + event.getAuthor().getDiscriminator(),
                    event.getMessage().getContentDisplay(),
                    event.getAuthor().getAvatarUrl())
            )
        );

        WrightBot.jda.retrieveUserById("257191456693813248").queue(user ->
            user.openPrivateChannel().queue(channel ->
                WrightBot.sendPrivateEmbed(channel, Color.RED,
                    event.getAuthor().getName() + "#" + event.getAuthor().getDiscriminator(),
                    event.getMessage().getContentDisplay(),
                    event.getAuthor().getAvatarUrl())
            )
        );
        */

        // Handle specific commands from authorized users
        if (event.getAuthor().getId().equals("257191456693813248")
                || event.getAuthor().getId().equals("147516950115778560")
                || event.getAuthor().getId().equals("344923394610954240")) {
            String[] args = event.getMessage().getContentRaw().split("\\s+");

            if (args.length > 2 && args[0].equals("!createwraccount")) {
                try {
                    AccountManager.signup(args[1], args[2]);
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                event.getAuthor().openPrivateChannel().queue(channel ->
                        channel.sendMessage("Created Wradmin account with username \"" + args[1] + "\".").queue()
                );

                WrightBot.socketManager.removeUser(args[1]);

                return;
            } else if (args.length > 1 && args[0].equals("!deletewraccount")) {
                try {
                    SQLManager.delete(args[1]);
                } catch (SQLException e) {
                    e.printStackTrace();
                }

                event.getAuthor().openPrivateChannel().queue(channel ->
                        channel.sendMessage("If username \"" + args[1] + "\" existed, it no longer does.").queue()
                );

                WrightBot.socketManager.removeUser(args[1]);

                return;
            }
        }

        // Log messages to all guilds in the "pm-logs" channel
        for (Guild guild : WrightBot.jda.getGuilds()) {
            WrightBot.sendEmbed(
                    WrightBot.getTextChannelByName(guild, "pm-logs"),
                    Color.RED,
                    event.getAuthor().getName() + "#" + event.getAuthor().getDiscriminator(),
                    event.getMessage().getContentDisplay(),
                    event.getAuthor().getAvatarUrl()
            );
        }
    }
}
