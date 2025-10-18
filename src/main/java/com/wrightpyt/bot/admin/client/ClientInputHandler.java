package com.wrightpyt.bot.admin.client;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.entities.*;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.entities.channel.concrete.VoiceChannel;
import net.dv8tion.jda.api.entities.channel.middleman.GuildChannel;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

public class ClientInputHandler extends Thread {

    private ChatClient client;
    private Guild guild;

    private static List<String> disabledUsers = new ArrayList<>();

    public ClientInputHandler(ChatClient client) {
        this.client = client;
        this.guild = WrightBot.jda.getGuildById(328734159155757058L);
    }

    @Override
    public void run() {
        while (true) {
            String input;

            try {
                int l1 = client.getInput().readInt();
                byte[] data = new byte[l1];

                if (l1 > 0) client.getInput().readFully(data, 0, l1);

                int l2 = client.getInput().readInt();
                byte[] params = new byte[l2];

                if (l2 > 0) client.getInput().readFully(params, 0, l2);

                try {
                    input = new String(client.getEncryption().interpretEncryptedData(data, params));
                } catch (Exception e) {
                    e.printStackTrace();
                    continue;
                }

                ClientState state = client.getState();

                if (input.equals("STATE_SPECIFY_USERNAME")) {
                    client.setState(ClientState.SPECIFY_USERNAME);
                    continue;
                } else if (input.equals("STATE_SPECIFY_PASSWORD")) {
                    if (client.getUsername() == null) {
                        client.send(InstructionType.HANDLE_ERROR, "NO_USERNAME_SPECIFIED");
                        continue;
                    }

                    client.setState(ClientState.SPECIFY_PASSWORD);
                    continue;
                } else if (input.equals("STATE_REQUEST_USER_ID")) {
                    client.setState(ClientState.REQUEST_USER_ID);
                    continue;
                } else if (input.equals("STATE_LOGOUT")) {
                    client.logout();
                    continue;
                } else if (input.equals("STATE_REQUEST_CHANNELS")) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    List<GuildChannel> channels = guild.getChannels();
                    StringBuilder text = new StringBuilder();

                    for (int i = 0; i < channels.size(); i++) {
                        GuildChannel channel = channels.get(i);

                        if (i != 0 && !(channel instanceof VoiceChannel)) {
                            text.append("^");
                        }

                        if (channel instanceof Category)
                            text.append(" > ").append(channel.getName()).append("$").append(channel.getId());

                        if (channel instanceof TextChannel)
                            text.append("#").append(channel.getName()).append("$").append(channel.getId());
                    }

                    client.send(InstructionType.RECEIVE_CHANNELS, text.toString());

                    continue;
                } else if (input.equals("STATE_SPECIFY_CHANNEL")) {
                    client.setState(ClientState.SPECIFY_CHANNEL);
                    continue;
                } else if (input.equals("STATE_ANNOUNCE")) {
                    client.setState(ClientState.ANNOUNCE);
                    continue;
                } else if (input.equals("STATE_REQUEST_USERS")) {
                    client.setState(ClientState.REQUEST_USERS);
                    continue;
                } else if (input.equals("STATE_ANNOUNCE_TAG")) {
                    client.setState(ClientState.ANNOUNCE_TAG);
                    continue;
                } else if (input.equals("STATE_REQUEST_USER_INFO")) {
                    client.setState(ClientState.REQUEST_USER_INFO);
                    continue;
                } else if (input.equals("STATE_KICK")) {
                    client.setState(ClientState.KICK);
                    continue;
                } else if (input.equals("STATE_BAN")) {
                    client.setState(ClientState.BAN);
                    continue;
                } else if (input.equals("STATE_STOP")) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    System.out.println("Shutdown initiated via admin panel...");
                    WrightBot.stop();
                    return;
                } else if (input.equals("STATE_RESTART")) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    System.out.println("Restart initiated via admin panel...");
                    WrightBot.restart();
                    return;
                }

                if (state == ClientState.SPECIFY_USERNAME) {
                    if (input.length() > 32) {
                        client.send(InstructionType.HANDLE_ERROR, "USERNAME_TOO_LONG");
                        continue;
                    }

                    client.setUsername(input);

                    /*int auth = client.authorize("");

                    if (auth == 0) {
                        client.send(InstructionType.HANDLE_INFO, "SIGNUP");
                    } else {
                        client.send(InstructionType.HANDLE_INFO, "PASSWORD");
                    }*/
                } else if (state == ClientState.SPECIFY_PASSWORD) {
                    System.out.println(client.getUsername());

                    for (String s : disabledUsers) {
                        System.out.println(s);
                    }

                    if (disabledUsers.contains(client.getUsername())) {
                        System.out.println("Disabled account " + client.getUsername() + " for receiving too many passwords attempts.");
                        client.send(InstructionType.HANDLE_ERROR, "DISABLED");
                        client.close();
                        continue;
                    }

                    int result = client.authorize(input);

                    if (result == 0) {
                        client.send(InstructionType.HANDLE_ERROR, "NO_ACCOUNT");
                    } else if (result == 1) {
                        client.send(InstructionType.HANDLE_ERROR, "INCORRECT_PASSWORD");
                    } else if (result == 2) {
                        System.out.println("Authorized client @ " + client.getAddress() + " to \"" + client.getUsername() + "\"");
                        client.send(InstructionType.HANDLE_INFO, "AUTHORIZED");
                    } else if (result == 3) {
                        if (!disabledUsers.contains(client.getUsername())) {
                            disabledUsers.add(client.getUsername());
                        }

                        System.out.println("Disabled account " + client.getUsername() + " for receiving too many passwords attempts.");
                        client.send(InstructionType.HANDLE_ERROR, "DISABLED");
                        client.close();
                    }
                } else if (state == ClientState.REQUEST_USER_ID) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    String id = guild.getMembersByName(input, false).get(0).getUser().getId();

                    client.send(InstructionType.RECEIVE_USER_ID, id);

                    // WrightBot.socketManager.sendMassMessage(client, client.getUsername(), input);
                }/* else if (state == ClientState.SIGN_UP_PASSWORD) {
                    if (client.getUsername() == null) {
                        client.send(InstructionType.HANDLE_ERROR, "NO_USERNAME_SPECIFIED");
                        continue;
                    }

                    int result = client.authorize("");

                    if (result != 0) {
                        client.send(InstructionType.HANDLE_ERROR, "ACCOUNT_ALREADY_EXISTS");
                        continue;
                    }

                    try {
                        AccountManager.signup(client.getUsername(), input);
                        client.authorize(input);
                        client.send(InstructionType.HANDLE_INFO, "SIGN_UP_SUCCESS");
                    } catch (SQLException ex) {
                        client.send(InstructionType.HANDLE_ERROR, "INTERNAL");
                    }
                } */else if (state == ClientState.SPECIFY_CHANNEL) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    client.setChannel(input);
                } else if (state == ClientState.ANNOUNCE) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    if (client.getChannel() == null) {
                        continue;
                    }

                    TextChannel channel = WrightBot.getTextChannelById(guild, client.getChannel());

                    if (channel == null) {
                        continue;
                    }

                    WrightBot.sendAnnouncement(channel, input, client.getUsername());
                } else if (state == ClientState.REQUEST_USERS) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    List<Member> members = new ArrayList<>();
                    StringBuilder r = new StringBuilder();

                    for (Member member : guild.loadMembers().get()) {
                        if (member.getUser().getName().toLowerCase().contains(input.toLowerCase())
                                || (member.getNickname() != null && member.getNickname().toLowerCase().contains(input.toLowerCase()))) {
                            members.add(member);
                        }
                    }

                    for (int i = 0; i < members.size(); i++) {
                        Member member = members.get(i);

                        if (i != 0) {
                            r.append("^");
                        }

                        String nickname = member.getNickname();
                        if (nickname == null) nickname = "null";

                        r.append(member.getUser().getName()).append("#").append(member.getUser().getDiscriminator()).append("$").append(nickname);
                    }

                    client.send(InstructionType.RECEIVE_USERS, r.toString());
                } else if (state == ClientState.REQUEST_USER_INFO) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    String[] split = input.split("#");

                    /*User user = WrightBot.jda.getUserByTag(split[0], split[1]);

                    if (user == null) {
                        client.send(InstructionType.HANDLE_ERROR, "USER_INFO_NOT_FOUND");
                        continue;
                    }*/

                    List<Member> members = guild.loadMembers().get();

                    Member member = null;
                    for (Member m : members) {
                        if (m.getUser().getName().equals(split[0]) && m.getUser().getDiscriminator().equals(split[1])) {
                            member = m;
                        }
                    }

                    if (member == null) {
                        client.send(InstructionType.HANDLE_ERROR, "USER_INFO_NOT_FOUND");
                        continue;
                    }

                    String avatarUrl = member.getAvatarUrl();

                    if (avatarUrl == null) {
                        avatarUrl = member.getUser().getAvatarUrl();
                    }

                    if (avatarUrl == null) {
                        avatarUrl = "https://i.ibb.co/tssWKJw/download-2.png";
                    }

                    String nick = member.getNickname() == null ? "None" : member.getNickname();
                    long joinTime = member.getTimeJoined().toEpochSecond() * 1000;

                    List<String> roleStrings = new ArrayList<>();

                    for (Role role : member.getRoles()) {
                        roleStrings.add(role.getName());
                    }

                    int score = 0, level;
                    try {
                        score = SQLManager.loadScore(member.getId());
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }

                    level = WrightBot.getLevel(score);

                    System.out.println(avatarUrl);

                    client.send(InstructionType.RECEIVE_USER_INFO, avatarUrl);
                    client.send(InstructionType.RECEIVE_USER_INFO, nick);
                    client.send(InstructionType.RECEIVE_USER_INFO, Long.toString(joinTime));
                    client.send(InstructionType.RECEIVE_USER_INFO, Integer.toString(roleStrings.size()));

                    for (String s : roleStrings) {
                        client.send(InstructionType.RECEIVE_USER_INFO, s);
                    }

                    client.send(InstructionType.RECEIVE_USER_INFO, Integer.toString(score));
                    client.send(InstructionType.RECEIVE_USER_INFO, Integer.toString(level));
                    client.send(InstructionType.RECEIVE_USER_INFO, member.getId());
                } else if (state == ClientState.ANNOUNCE_TAG) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    if (client.getChannel() == null) {
                        continue;
                    }

                    TextChannel channel = WrightBot.getTextChannelById(guild, client.getChannel());

                    if (channel == null) {
                        continue;
                    }

                    String announcement;

                    switch (input) {
                        case "EVERYONE":
                            announcement = "@everyone";
                            break;
                        case "HERE":
                            announcement = "@here";
                            break;
                        case "UPLOADS":
                            announcement = WrightBot.getRoleByName(guild, "Uploads").getAsMention();
                            break;
                        case "ANNOUNCEMENTS":
                            announcement = WrightBot.getRoleByName(guild, "Announcements").getAsMention();
                            break;
                        default:
                            return;
                    }

                    WrightBot.sendTag(channel, announcement);
                } else if (state == ClientState.KICK) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    Member member = guild.retrieveMemberById(input).complete();

                    if (member == null) {
                        client.send(InstructionType.HANDLE_ERROR, "USER_INFO_NOT_FOUND");
                        continue;
                    }

                    member.kick().queue();
                } else if (state == ClientState.BAN) {
                    if (!client.isAuthorized()) {
                        client.send(InstructionType.HANDLE_ERROR, "NOT_AUTHORIZED");
                        continue;
                    }

                    Member member = guild.retrieveMemberById(input).complete();

                    if (member == null) {
                        client.send(InstructionType.HANDLE_ERROR, "USER_INFO_NOT_FOUND");
                        continue;
                    }

                    member.ban(0, TimeUnit.DAYS);
                }
            } catch (IOException ex) {
                WrightBot.socketManager.removeClient(client);
                return;
            }
        }
    }
}