package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.sql.SQLException;
import java.time.format.TextStyle;
import java.util.Locale;

public class ScoreCommand extends Command {

    @Override
    public String invoke() {
        return "score";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        Member member = event.getMember();
        User user = event.getAuthor();
        String name = event.getMember().getEffectiveName();

        if (!event.getMessage().getMentions().getMembers().isEmpty()) {
            Member mention = event.getMessage().getMentions().getMembers().get(0);

            member = mention;
            user = mention.getUser();
            name = mention.getEffectiveName();
        }

        int score = -1;
        try {
            score = SQLManager.loadScore(user.getId());
        } catch (SQLException e) {
            e.printStackTrace();
        }

        WrightBot.sendEmbed(event.getChannel().asTextChannel(), member.getColor(), name,
                "Score: " + score + "\nLevel: " + WrightBot.getLevel(score)
                        + "\nJoin Date: " + member.getTimeJoined().getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH)
                        + " " + member.getTimeJoined().getDayOfMonth()+ " " + member.getTimeJoined().getYear(), user.getAvatarUrl());
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " requested a score.";
    }
}
