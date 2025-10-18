package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.admin.SQLManager;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class RedactWarningCommand extends Command {

    public RedactWarningCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "redactwarning";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length < 2) {
            event.getChannel().sendMessage("Usage: !redactwarning <mention> <id>").queue();
            return;
        }

        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("You must mention a user.").queue();
            return;
        }

        int id = -1;
        try {
            id = Integer.parseInt(args[1]);
        } catch (NumberFormatException ex) {
            event.getChannel().sendMessage("Message ID must be a valid integer.").queue();
            return;
        }

        boolean success = SQLManager.redactWarning(event.getMessage().getMentions().getMembers().get(0).getId(), id);

        if (success)
            event.getChannel().sendMessage("Redacted warning.").queue();
        else
            event.getChannel().sendMessage("There is no active warning under that ID.").queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " redacted a warning.";
    }
}
