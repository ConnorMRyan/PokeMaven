package ActionStuff.Move;

import ActionStuff.ActionResult;
import MonsterStuff.Monster;

/** A move that gives the user back a share of its health, such as Recover. */
public class HealMove extends MoveBase {
    private final int percent;

    public HealMove(String name, int PP, int percent) {
        this.name = name;
        this.currentPP = PP;
        this.maxPP = PP;
        this.percent = percent;
    }

    @Override
    public ActionResult execute(Monster user, Monster defender) {
        if (!canUse() || user.fainted) {
            return ActionResult.failed();
        }
        int before = user.getCurrentHp();
        user.heal(user.getTOTAL_HP() * percent / 100);
        usePP();
        System.out.println(user.getNAME() + " used " + name + " and got back " + (user.getCurrentHp() - before) + " HP");
        return ActionResult.success();
    }

    /** It does no damage. The computer decides separately when healing is worth a turn. */
    @Override
    public double estimateEffect(Monster user, Monster defender) {
        return 0;
    }

    @Override
    public String toString() {
        return name;
    }
}
