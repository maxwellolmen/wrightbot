package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;
import java.util.concurrent.TimeUnit;

public class SlowmodeCommand extends Command {

    public SlowmodeCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "slowmode";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length < 1) {
            event.getMessage().delete().queueAfter(5, TimeUnit.SECONDS);
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Usage: !slowmode <seconds|off>", 5);
            return;
        }

        if (args[0].equalsIgnoreCase("off") || args[0].equalsIgnoreCase("0")) {
            event.getChannel().asTextChannel().getManager().setSlowmode(0).queue();
            WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.BLUE, null, "Disabled slow mode.", null);
            return;
        }

        int seconds;
        try {
            seconds = Integer.parseInt(args[0]);
        } catch (NumberFormatException ex) {
            event.getMessage().delete().queueAfter(5, TimeUnit.SECONDS);
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Seconds must be a valid integer between 0 and 120.", 5);
            return;
        }

        if (seconds < 0 || seconds > 120) {
            event.getMessage().delete().queueAfter(5, TimeUnit.SECONDS);
            WrightBot.sendExpire(event.getChannel().asTextChannel(), "Seconds must be a valid integer between 0 and 120.", 5);
            return;
        }

        event.getChannel().asTextChannel().getManager().setSlowmode(seconds).queue();
        WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.BLUE, null, "Slowmode enabled for " + seconds + " seconds.", null);
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return " toggled slowmode.";
    }
}
