package ActionStuff.Move;

import ActionStuff.ActionResult;
import MonsterStuff.Monster;

public class HealMove extends MoveBase {
    private static final String CLASS_META_KEY = "HealMove";

    int priority = 0;
    int amountHealed;

    HealMove(int amountHealed) {
        this.amountHealed = amountHealed;
    }

    @Override
    public ActionResult execute(Monster user, Monster defender) {
        if (!canUse() || user.fainted) {
            return ActionResult.failed();
        }
        user.heal(amountHealed);
        usePP();
        return ActionResult.success();
    }

    @Override
    public String printMove() {
        return null;
    }

    @Override
    public double estimateEffect(Monster user, Monster defender) {
        return -1 * amountHealed;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }
}
