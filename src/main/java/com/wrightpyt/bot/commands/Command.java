package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public abstract class Command {

    private String[] reqs = null;

    public Command() {}

    public Command(String... reqs) {
        this.reqs = reqs;
    }

    public boolean checkReqs(Member member) {
        for (String req : reqs) {
            if (!member.getRoles().contains(WrightBot.getRoleByName(member.getGuild(), req))) {
                return false;
            }
        }

        return true;
    }

    public abstract String invoke();

    public void process(MessageReceivedEvent event, String[] args) {
        if (reqs != null && !checkReqs(event.getMember())) {
            event.getChannel().sendMessage("You do not have permission to use this command.").queue();
            return;
            //Make red embed pls
        }

        execute(event, args);
        System.out.println("[Command] " + log(event, args, event.getAuthor().getName() + "#" + event.getAuthor().getDiscriminator()));
    }

    public abstract void execute(MessageReceivedEvent event, String[] args);

    public abstract String log(MessageReceivedEvent event, String[] args, String user);
}