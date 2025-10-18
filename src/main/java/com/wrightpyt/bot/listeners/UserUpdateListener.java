package com.wrightpyt.bot.listeners;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.events.guild.member.GuildMemberJoinEvent;
import net.dv8tion.jda.api.events.guild.member.GuildMemberRemoveEvent;
import net.dv8tion.jda.api.events.guild.member.update.GuildMemberUpdateNicknameEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;

import java.awt.*;

public class UserUpdateListener extends ListenerAdapter {

    @Override
    public void onGuildMemberJoin(GuildMemberJoinEvent event) {
        WrightBot.addRoleByName(event.getGuild(), event.getMember(), "Member");

        // WrightBot.getTextChannelByName(event.getGuild(), "new-users").sendMessage("Welcome " + event.getMember().getAsMention() + " to the TCMM Discord Server!").queue();

        WrightBot.sendEmbed(WrightBot.getTextChannelByName(event.getGuild(), "user-updates"), Color.decode("#2EFF00"), null, "<:arrow_right:434186990058078229> User @" + event.getMember().getUser().getName() + " (" + event.getMember().getUser().getId() + ") has joined the server.", null);
    }

    @Override
    public void onGuildMemberRemove(GuildMemberRemoveEvent event) {
        String username = event.getUser().getName();
        String userId = event.getUser().getId();

        WrightBot.sendEmbed(
                WrightBot.getTextChannelByName(event.getGuild(), "user-updates"),
                Color.decode("#FF0000"),
                null,
                "<:arrow_left:519284550048677889> User @" + username + " (" + userId + ") has left the server.",
                null
        );
    }

    @Override
    public void onGuildMemberUpdateNickname(GuildMemberUpdateNicknameEvent event) {
        WrightBot.sendEmbed(WrightBot.getTextChannelByName(event.getGuild(), "user-updates"), Color.decode("#FCE300"), "User @" + event.getMember().getUser().getName() + " has changed their nickname.",
                "Old Nickname: " + event.getOldNickname() + "\nNew Nickname: " + event.getNewNickname(), null);
    }
}
