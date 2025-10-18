package com.wrightpyt.bot.commands;

import net.dv8tion.jda.api.entities.Message;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

import java.util.ArrayList;
import java.util.List;

public class ClearCommand extends Command {

    public ClearCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "clear";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (args.length == 0) {
            event.getChannel().sendMessage("!clear <# of previous messages>").queue();
            return;
        }

        int amount = -1;
        try {
            amount = Integer.parseInt(args[0]);
        } catch (NumberFormatException ex) {
            event.getChannel().sendMessage("You must enter a valid number of messages to delete.").queue();
            return;
        }

        if (amount < 2 || amount > 100) {
            event.getChannel().sendMessage("Amount of messages must be within 2-100.").queue();
            return;
        }

        List<Message> messages = event.getChannel().getHistory().retrievePast(amount).complete();

        List<String> ids = new ArrayList<>();
        for (Message message : messages) {
            ids.add(message.getId());
        }

        event.getChannel().asTextChannel().deleteMessagesByIds(ids).queue();
        event.getMessage().delete().queue();
        event.getChannel().sendMessage("Deleted previous " + amount + " messages.").queue();
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return null;
    }
}
