package BattleStuff;

import MonsterStuff.Status;

public class ApplyStatusEffect implements BattleEffect {
    private final boolean targetOpponent;
    private final Status status;

    public ApplyStatusEffect(boolean targetOpponent, Status status) {
        this.targetOpponent = targetOpponent;
        this.status = status;
    }

    @Override
    public void apply(Team actingTeam, Team targetTeam) {
        if (targetOpponent) {
            if (targetTeam.activeMonster != null) {
                targetTeam.activeMonster.setStatus(status);
            }
            return;
        }
        if (actingTeam.activeMonster != null) {
            actingTeam.activeMonster.setStatus(status);
        }
    }
}