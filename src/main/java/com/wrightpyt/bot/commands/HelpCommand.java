package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;

public class HelpCommand extends Command {

    @Override
    public String invoke() {
        return "help";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.RED, "WrightBot Commands:",
                        "!help: This command!\n" +
                        "!ping: Test if the bot is working.\n" +
                        "!role: Assign a self role.\n" +
                        "!score: Check the score of yourself or another member.\n" +
                        "!top: See our scoreboard.\n" +
                        "!uploads: Toggle upload notifications on/off."
                , null);
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " asked for help.";
    }
}
