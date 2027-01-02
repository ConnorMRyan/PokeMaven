package BattleStuff;

import ActionStuff.BattleAction;
import ActionStuff.Item.HealingItem;
import ActionStuff.Move.MoveBase;
import ActionStuff.SwitchMonster;
import MonsterStuff.Monster;

public class ActionValidator {

    public boolean isLegal(TurnAction turnAction) {
        if (turnAction == null) {
            return false;
        }
        Team actingTeam = turnAction.getActingTeam();
        Team targetTeam = turnAction.getTargetTeam();
        BattleAction action = turnAction.getAction();
        if (actingTeam == null || targetTeam == null || action == null) {
            return false;
        }
        Monster user = actingTeam.activeMonster;
        Monster defender = targetTeam.activeMonster;
        if (user == null || defender == null || user.isFainted()) {
            return false;
        }
        // The action was chosen for a monster that is no longer out
        if (user != turnAction.getUser()) {
            return false;
        }

        if (action instanceof MoveBase) {
            return ((MoveBase) action).canUse() && !defender.isFainted();
        }
        if (action instanceof SwitchMonster) {
            return ((SwitchMonster) action).isValid(user);
        }
        if (action instanceof HealingItem) {
            return ((HealingItem) action).canUse(user);
        }
        return true;
    }
}