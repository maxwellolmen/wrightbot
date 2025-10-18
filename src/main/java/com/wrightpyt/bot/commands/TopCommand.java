package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TopCommand extends Command {

    @Override
    public String invoke() {
        return "top";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        ArrayList<String> rankedList = SQLManager.getRankedList(event.getGuild());

        int page = 1;

        if (args.length > 0) {
            try {
                page = Integer.parseInt(args[0]);
            } catch (NumberFormatException ex) {
                event.getChannel().sendMessage("Please specify a valid page number.").queue();
                return;
            }
        }

        if (page < 1 || rankedList.size() <= (page - 1) * 10) {
            event.getChannel().sendMessage("That page number is outside of the valid range.").queue();
            return;
        }

        List<String> reducedList;

        try {
            if (rankedList.size() <= page * 10 - 1) {
                reducedList = rankedList.subList((page - 1) * 10, rankedList.size());
            } else {
                reducedList = rankedList.subList((page - 1) * 10, page * 10);
            }
        } catch (IndexOutOfBoundsException ex) {
            event.getChannel().sendMessage("That page number is outside of the valid range.").queue();
            return;
        }

        String title = "Server Leaderboard:";
        StringBuilder content = new StringBuilder();

        for (int i = 0; i < reducedList.size(); i++) {
            String playerId = reducedList.get(i);

            if (i != 0) {
                content.append("\n");
            }

            int score = 0;
            try {
                score = SQLManager.loadScore(playerId);
            } catch (SQLException e) {
                e.printStackTrace();
            }

            content.append("**").append(i + 1 + (page - 1) * 10).append("**").append(". ").append(event.getGuild().retrieveMemberById(playerId).complete().getEffectiveName()).append(" (Score: ").append("**").append(score).append("**").append(", Level: ").append("**").append(WrightBot.getLevel(score)).append("**").append(")");
        }

        WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.RED, title, content.toString(), null);
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " requested a scoreboard listing.";
    }
}
