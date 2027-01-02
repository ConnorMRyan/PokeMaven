package ActionStuff.Move;

import ActionStuff.ActionResult;
import ActionStuff.BattleAction;
import MonsterStuff.Monster;

public abstract class MoveBase extends BattleAction {
    int type;
    public String name;
    int currentPP;
    int maxPP;
    MoveBase(){
    }
    public ActionResult execute(Monster user, Monster defender) {
        return ActionResult.failed();
    }

    public boolean canUse() {
        return currentPP > 0;
    }


    void usePP() {
        if (currentPP > 0) {
            currentPP = currentPP - 1;
        }
    }

    public int getCurrentPP() {
        return this.currentPP;
    }

    public int getMaxPP() {
        return this.maxPP;
    }

    public void refillPP() {
        if (maxPP > 0) {
            currentPP = maxPP;
        }
    }

    public void setPriority(int priority) {
        this.priority = priority;
    }

    @Override
    public int getPriority() {
        return priority;
    }

    public abstract double estimateEffect(Monster user, Monster defender);
}
