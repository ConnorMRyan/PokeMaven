package ActionStuff;

import BattleStuff.Team;
import MonsterStuff.Monster;

import java.util.ArrayList;
import java.util.Collections;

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
        ArrayList<Monster> tl = team.getTeamList();
        Collections.swap(tl, tl.indexOf(user), id);
        return ActionResult.success();
    }

    public boolean isValid(Monster user) {
        if (id < 0 || id >= team.numPokemon()) {
            return false;
        }
        ArrayList<Monster> tl = team.getTeamList();
        int currentIndex = tl.indexOf(user);
        Monster target = tl.get(id);
        return !(currentIndex == -1 || id == currentIndex || target.fainted);
    }

    @Override
    public int getPriority() {
        return priority;
    }
}
