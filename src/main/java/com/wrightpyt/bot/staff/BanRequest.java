package com.wrightpyt.bot.staff;

import com.wrightpyt.bot.WrightBot;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Member;
import net.dv8tion.jda.api.entities.UserSnowflake;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class BanRequest {

    private Guild guild;
    private RequestManager reqManager;
    private Member member;
    private Member requester;

    private List<Member> approvers;

    public BanRequest(Guild guild, RequestManager reqManager, Member member, Member requester) {
        this.guild = guild;
        this.reqManager = reqManager;
        this.member = member;
        this.requester = requester;

        this.approvers = new ArrayList<>();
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

        if (approvers.contains(approver)) {
            return 2;
        }

        if (approver.getRoles().contains(WrightBot.getRoleByName(guild, "Owner"))) {
            process();
            return 3;
        } else {
            approvers.add(approver);

            if (approvers.size() >= 2) {
                process();
                return 4;
            }

            return 5;
        }
    }

    public void veto() {
        reqManager.removeBanRequest(this);
    }

    public void process() {
        guild.ban(Collections.singleton(UserSnowflake.fromId(member.getId())), Duration.ZERO).queue();
        reqManager.removeBanRequest(this);

        member.getUser().openPrivateChannel().queue(channel -> channel.sendMessage("Per approval of the staff team, you have been banned from TCMM." +
                " If you need to appeal this decision, please contact us at admin@tcmm.us.").queue());
    }
}
