package ActionStuff;

import BattleStuff.Team;
import MonsterStuff.Monster;

public class SwitchMonster extends BattleAction {
    private final Team team;
    private final int id;
    private final int priority;

    public SwitchMonster(Team team, int id) {
        this.team = team;
        this.id = id;
        this.priority = 6;

    }

    @Override
    public ActionResult execute(Monster user, Monster defender) {
        if (!isValid(user)) {
            return ActionResult.failed();
        }
        team.sendOut(id);
        System.out.println(team.getTrainerName() + " sent out " + team.activeMonster.getNAME() + ".");
        return ActionResult.success();
    }

    public boolean isValid(Monster user) {
        if (id < 0 || id >= team.numPokemon()) {
            return false;
        }
        // Two of the same Pokemon count as equal, so this asks whether it's the very same one
        Monster target = team.getMonster(id);
        return target != user && !target.fainted;
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
