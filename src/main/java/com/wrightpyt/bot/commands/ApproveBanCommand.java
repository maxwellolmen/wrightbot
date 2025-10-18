package com.wrightpyt.bot.commands;

import com.wrightpyt.bot.WrightBot;
import com.wrightpyt.bot.staff.BanRequest;
import com.wrightpyt.bot.staff.RequestManager;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;

public class ApproveBanCommand extends Command {

    public ApproveBanCommand() {
        super("Staff Team");
    }

    @Override
    public String invoke() {
        return "approveban";
    }

    @Override
    public void execute(MessageReceivedEvent event, String[] args) {
        if (event.getMessage().getMentions().getMembers().isEmpty()) {
            event.getChannel().sendMessage("You have to mention somebody.").queue();
            return;
        }

        Member member = event.getMessage().getMentions().getMembers().get(0);
        String id = event.getGuild().getId();

        if (member.getRoles().contains(WrightBot.getRoleByName(event.getGuild(), "Staff"))) {
            event.getChannel().sendMessage("You can't open a ban request on a staff member.").queue();
            return;
        }

        if (!WrightBot.reqManagers.containsKey(id)) {
            WrightBot.reqManagers.put(id, new RequestManager());
        }

        RequestManager reqManager = WrightBot.reqManagers.get(id);

        if (!reqManager.hasBanRequest(member)) {
            event.getChannel().sendMessage("There isn't an active ban request on that user. Use !requestban " + member.getAsMention() + ".").queue();
            return;
        }

        BanRequest req = reqManager.getBanRequest(member);
        int result = req.approve(event.getMember());

        if (result == 1) {
            event.getChannel().sendMessage("You must have other staff members approve your ban.").queue();
        } else if (result == 2) {
            event.getChannel().sendMessage("You've already approved that ban.").queue();
        } else if (result == 3 || result == 4) {
            event.getChannel().sendMessage("Request approved! " + member.getAsMention() + " is now banned (owner override).").queue();

            if (event.getChannel().asTextChannel() != WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests"))
                WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests").sendMessage(member.getAsMention()
                        + "'s ban request has been approved (owner override).").queue();
        } else {
            event.getChannel().sendMessage("2 out of 3 request approvals have been received to ban " + member.getAsMention() + ". Use \"!approveban " + member.getAsMention() + "\" to approve this request.").queue();

            if (event.getChannel().asTextChannel() != WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests"))
                WrightBot.getTextChannelByName(event.getGuild(), "kick-ban-requests").sendMessage("The request to ban " + member.getAsMention()
                        + " has been approved by " + event.getMember().getAsMention() + ". 2 out of 3 request approvals received.").queue();
        }
    }

    @Override
    public String log(MessageReceivedEvent event, String[] args, String user) {
        return user + " approved a ban.";
    }
}
