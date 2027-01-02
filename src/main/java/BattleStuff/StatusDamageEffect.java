package BattleStuff;

import MonsterStuff.Monster;
import MonsterStuff.Status;

/** A burn or poison takes a sixteenth of full health at the end of each turn. */
public class StatusDamageEffect implements BattleEffect {
    @Override
    public void apply(Team actingTeam, Team targetTeam) {
        hurt(actingTeam, targetTeam);
        hurt(targetTeam, actingTeam);
    }

    private void hurt(Team team, Team rival) {
        Monster monster = team.activeMonster;
        // Once a battle is won, nobody faints any more
        if (monster == null || monster.isFainted() || !rival.canContinue()) {
            return;
        }
        if (monster.getStatus() != Status.BURN && monster.getStatus() != Status.POISON) {
            return;
        }
        monster.takeDamage(Math.max(1, monster.getTOTAL_HP() / 16));
        System.out.println(monster.getNAME() + " was hurt by its " + (monster.getStatus() == Status.BURN ? "burn" : "poison"));
    }
}
