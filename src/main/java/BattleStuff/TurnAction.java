package BattleStuff;

import ActionStuff.BattleAction;
import MonsterStuff.Monster;

public class TurnAction {
    private final Team actingTeam;
    private final Team targetTeam;
    private final BattleAction action;
    /** The monster the action was chosen for. */
    private final Monster user;

    public TurnAction(Team actingTeam, Team targetTeam, BattleAction action) {
        this.actingTeam = actingTeam;
        this.targetTeam = targetTeam;
        this.action = action;
        this.user = actingTeam == null ? null : actingTeam.activeMonster;
    }

    public Team getActingTeam() {
        return actingTeam;
    }

    public Team getTargetTeam() {
        return targetTeam;
    }

    public BattleAction getAction() {
        return action;
    }

    public Monster getUser() {
        return user;
    }
}