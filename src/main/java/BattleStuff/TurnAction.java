package BattleStuff;

import ActionStuff.BattleAction;

public class TurnAction {
    private final Team actingTeam;
    private final Team targetTeam;
    private final BattleAction action;

    public TurnAction(Team actingTeam, Team targetTeam, BattleAction action) {
        this.actingTeam = actingTeam;
        this.targetTeam = targetTeam;
        this.action = action;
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
}