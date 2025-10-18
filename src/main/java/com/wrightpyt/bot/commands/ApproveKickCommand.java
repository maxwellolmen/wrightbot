package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.staff.KickRequest;
import com.wrightpyt.bot.staff.RequestManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class ApproveKickCommand extends Command {

    public ApproveKickCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "approvekick";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("You have to mention somebody.").queue();
            return;
        }

        Member member = event.getMessage().getMentions().getMembers().get(0);
        String id = event.getGuild().getId();

        if (!WrightBot.reqManagers.containsKey(id)) {
            WrightBot.reqManagers.put(id, new RequestManager());
        }

        if (member.getRoles().contains(WrightBot.getRoleByName(event.getGuild(), "Staff"))) {
            event.getChannel().sendMessage("You can't open a request on a staff member.").queue();
            return;
        }

        RequestManager reqManager = WrightBot.reqManagers.get(id);

        if (!reqManager.hasKickRequest(member)) {
            event.getChannel().sendMessage("There isn't an active kick request on that user. Use !requestkick " + member.getAsMention() + ".").queue();
            return;
        }

        KickRequest req = reqManager.getKickRequest(member);
        int result = req.approve(event.getMember());

        if (result == 1) {
            event.getChannel().sendMessage("You must have other staff members approve your kick.").queue();
        } else if (result == 2 || result == 3) {
            event.getChannel().sendMessage("Request approved! " + member.getAsMention() + " has been kicked.").queue();
            if (event.getChannel() != WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests"))
                WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests").sendMessage("The request to kick " + member.getAsMention()
                        + " has been approved.").queue();
        }
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " approved a kick.";
    }
}
