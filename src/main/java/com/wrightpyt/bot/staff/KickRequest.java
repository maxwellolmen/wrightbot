package com.wrightpyt.bot.staff;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;

public class KickRequest {

    private Guild guild;
    private RequestManager reqManager;
    private Member member;
    private Member requester;

    public KickRequest(Guild guild, RequestManager reqManager, Member member, Member requester) {
        this.guild = guild;
        this.reqManager = reqManager;
        this.member = member;
        this.requester = requester;
    }

    public Guild getGuild() {
        return guild;
    }

    public Member getMember() {
        return member;
    }

    public Member getRequester() {
        return requester;
    }

    public int approve(Member approver) {
        if (requester == approver) {
            return 1;
        }

        process();

        if (approver.getRoles().contains(WrightBot.getRoleByName(guild, "Owner"))) {
            return 2;
        } else {
            return 3;
        }
    }

    public void veto() {
        reqManager.removeKickRequest(this);
    }

    public void process() {
        guild.kick(member).queue();
        reqManager.removeKickRequest(this);

        member.getUser().openPrivateChannel().queue(channel -> channel.sendMessage("Per approval of the staff team, you have been kicked from TCMM." +
                " If you need to appeal this decision, please contact us at admin@tcmm.us.").queue());
    }
}