package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.Warning;
import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.entities.User;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.List;

public class WarningListCommand extends Command {

    public WarningListCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "warninglist";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("You must mention a user.").queue();
            return;
        }

        User user = event.getMessage().getMentions().getMembers().get(0).getUser();

        List<Warning> warnings = SQLManager.getActiveWarnings(user.getId());

        if (warnings == null || warnings.isEmpty()) {
            event.getChannel().sendMessage("This user has no warnings.").queue();
            return;
        }

        StringBuilder builder = new StringBuilder();

        for (int i = 0; i < warnings.size(); i++) {
            if (i != 0) builder.append("\n\n");

            Warning warning = warnings.get(i);
            builder.append("ID ").append(warning.getId()).append(": ").append(warning.getReason());
            String formatted = new SimpleDateFormat("MM-dd-yyyy hh:mm a").format(warning.getTimestamp());
            builder.append("\nWarned by <@").append(warning.getWarnerId()).append("> at ").append(formatted);
        }

        WrightBot.sendEmbed(event.getChannel().asTextChannel(), Color.RED, user.getName() + "'s warnings", builder.toString(), null);
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " inquired about a player's warnings.";
    }
}
