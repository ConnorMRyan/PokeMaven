package BattleStuff;

import MonsterStuff.Monster;
import MonsterStuff.Status;

public class BurnResidualEffect implements BattleEffect {
    @Override
    public void apply(Team actingTeam, Team targetTeam) {
        applyBurnDamage(actingTeam.activeMonster);
        applyBurnDamage(targetTeam.activeMonster);
    }

    private void applyBurnDamage(Monster monster) {
        if (monster == null || monster.isFainted() || monster.getStatus() != Status.BURN) {
            return;
        }
        int burnDamage = Math.max(1, monster.getTOTAL_HP() / 16);
        monster.takeDamage(burnDamage);
    }
}