package com.wrightpyt.bot;

import com.wrightpyt.bot.admin.SQLManager;
import com.wrightpyt.bot.admin.SocketHandler;
import com.wrightpyt.bot.admin.SocketManager;
import com.wrightpyt.bot.listeners.CommandListener;
import com.wrightpyt.bot.listeners.MessageUpdateListener;
import com.wrightpyt.bot.listeners.PrivateMessageListener;
import com.wrightpyt.bot.listeners.UserUpdateListener;
import com.wrightpyt.bot.staff.RequestManager;
import net.dv8tion.jda.api.*;
import net.dv8tion.jda.api.entities.*;
import net.dv8tion.jda.api.entities.channel.concrete.PrivateChannel;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.dv8tion.jda.api.utils.messages.MessageCreateBuilder;

import java.awt.*;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WrightBot {

    public static SocketHandler socketHandler;
    public static SocketManager socketManager;

    public static JDA jda;

    public static Map<String, RequestManager> reqManagers = new HashMap<>();
    // public static Guild guild = null;

    public static Guild wpd = null;

    public static void main(String[] args) throws Exception {
        main(args, false);
    }

    public static void main(String[] args, boolean restart) throws Exception {
        jda = null;

        String key;
        try (BufferedReader keyReader = new BufferedReader(new FileReader("/home/maxwell/wrightbot-critical/key.txt"))) {
            key = keyReader.readLine();
        } catch (IOException e) {
            System.out.println("COULD NOT FIND KEY FILE! EXITING!");
            System.exit(0);
            return;
        }
        
        JDABuilder jb = JDABuilder.createDefault(key).enableIntents(GatewayIntent.GUILD_MEMBERS, GatewayIntent.MESSAGE_CONTENT);//.setChunkingFilter(ChunkingFilter.ALL).setMemberCachePolicy(MemberCachePolicy.ALL).enableIntents(GatewayIntent.GUILD_MEMBERS);
        jb.addEventListeners(new CommandListener(), new MessageUpdateListener(), new PrivateMessageListener(), new UserUpdateListener());
        jda = jb.build();
        jda.setAutoReconnect(true);

        wpd = jda.getGuildById("328734159155757058");

        SQLManager.openConnection();
        SQLManager.start();

        String playing = SQLManager.getStringSetting("playing");

        if (playing != null) jda.getPresence().setActivity(Activity.playing(playing));

        if (restart) {
            socketManager.close();
        } else {
            socketManager = new SocketManager();
            socketHandler = new SocketHandler(3103, socketManager);

            socketHandler.start();
        }
    }

    public static void stop() {
        stop(true);
    }

    public static void stop(boolean endProgram) {
        try {
            jda.shutdown();
            SQLManager.close();
            if (endProgram) {
                WrightBot.socketHandler.close();
                WrightBot.socketManager.close();
            }
        } catch (SQLException | IOException e) {
            e.printStackTrace();
        }

        if (endProgram) {
            System.exit(0);
        }
    }

    public static void restart() {
        stop(false);
        try {
            WrightBot.main(null, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static TextChannel getTextChannelByName(Guild guild, String name) {
        List<TextChannel> channels = guild.getTextChannelsByName(name, true);

        if (channels == null || channels.size() == 0) {
            return null;
        }

        return channels.get(0);
    }

    public static TextChannel getTextChannelById(Guild guild, String id) {
        return guild.getTextChannelById(id);
    }

    public static Role getRoleByName(Guild guild, String name) {
        List<Role> roles = guild.getRolesByName(name, true);

        if (roles == null || roles.size() == 0) {
            return null;
        }

        return roles.get(0);
    }

    public static Role[] getRolesByName(Guild guild, String[] names) {
        Role[] roles = new Role[names.length];

        for (int i = 0; i < names.length; i++) {
            roles[i] = getRoleByName(guild, names[i]);
        }

        return roles;
    }

    public static Role getRoleById(Guild guild, String id) {
        return guild.getRoleById(id);
    }

    public static void addRoleByName(Guild guild, Member member, String role) {
        guild.addRoleToMember(member, getRoleByName(guild, role)).queue();
    }

    public static boolean hasRole(Guild guild, Member member, String name) {
        Role role = getRoleByName(guild, name);

        return role != null && member.getRoles().contains(role);
    }

    public static boolean toggleRole(Guild guild, Member member, String name) {
        Role role = getRoleByName(guild, name);

        if (role == null) {
            return false;
        }

        if (member.getRoles().contains(role)) {
            guild.removeRoleFromMember(member, role).queue();
            return false;
        } else {
            guild.addRoleToMember(member, role).queue();
            return true;
        }
    }

    public static void sendEmbed(TextChannel channel, Color color, String title, String description, String thumbnail) {
        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setColor(color);
        embedBuilder.setTitle(title);
        embedBuilder.setDescription(description);
        embedBuilder.setThumbnail(thumbnail);

        MessageCreateBuilder messageCreateBuilder = new MessageCreateBuilder();
        messageCreateBuilder.setEmbeds(embedBuilder.build());

        channel.sendMessage(messageCreateBuilder.build()).queue();
    }

    public static void sendEmbed(TextChannel channel, Color color, String title, String description, String thumbnail, String footer) {
        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setColor(color);
        embedBuilder.setTitle(title);
        embedBuilder.setDescription(description);
        embedBuilder.setThumbnail(thumbnail);
        embedBuilder.setFooter(footer, null);

        MessageCreateBuilder messageCreateBuilder = new MessageCreateBuilder();
        messageCreateBuilder.setEmbeds(embedBuilder.build());

        channel.sendMessage(messageCreateBuilder.build()).queue();
    }

    public static void sendPrivateEmbed(PrivateChannel channel, Color color, String title, String description, String thumbnail) {
        EmbedBuilder embedBuilder = new EmbedBuilder();
        embedBuilder.setColor(color);
        embedBuilder.setTitle(title);
        embedBuilder.setDescription(description);
        embedBuilder.setThumbnail(thumbnail);

        MessageCreateBuilder messageCreateBuilder = new MessageCreateBuilder();
        messageCreateBuilder.setEmbeds(embedBuilder.build());

        channel.sendMessage(messageCreateBuilder.build()).queue();
    }

    public static void sendExpire(TextChannel channel, String message, int seconds) {
        MessageCreateBuilder messageCreateBuilder = new MessageCreateBuilder();
        messageCreateBuilder.setContent(message);

        channel.sendMessage(messageCreateBuilder.build()).queue(sentMessage -> {
            // Schedule the message deletion after the specified delay
            channel.deleteMessageById(sentMessage.getId()).queueAfter(seconds, java.util.concurrent.TimeUnit.SECONDS);
        });
    }

    public static void sendTag(TextChannel channel, String tag) {
        channel.sendMessage(tag).queue();
    }

    public static void sendAnnouncement(TextChannel channel, String text, String sender) {
        sendEmbed(channel, Color.YELLOW, null, text, null, "Sent by " + sender);
    }

    public static int getLevel(int score) {
        return (int) (1 + Math.floor(score / 250));
    }
}