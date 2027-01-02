package BattleStuff;

import ActionStuff.ActionResult;

import ActionStuff.Move.MoveBase;
import MonsterStuff.Monster;
import MonsterStuff.Status;
import Utils.Dice;

import java.util.ArrayList;
import java.util.Comparator;

public class TurnResolver {
    private final ActionValidator actionValidator = new ActionValidator();

    /** Plays one turn. A monster that faints stays out until the battle replaces it. */
    public void resolveTurn(TurnAction firstAction, TurnAction secondAction) {
        ArrayList<TurnAction> actionQueue = new ArrayList<>();
        actionQueue.add(firstAction);
        actionQueue.add(secondAction);
        ArrayList<BattleEffect> endTurnEffects = new ArrayList<>();
        endTurnEffects.add(new StatusDamageEffect());

        actionQueue.sort(Comparator
                .comparingInt((TurnAction turnAction) -> turnAction.getAction().getPriority())
                .thenComparingInt(turnAction -> turnAction.getActingTeam().activeMonster.getEffectiveSPD())
                .thenComparingInt(turnAction -> turnAction == firstAction ? 1 : 0)
                .reversed());

        for (TurnAction turnAction : actionQueue) {
            executeAction(turnAction, endTurnEffects);
        }

        for (BattleEffect battleEffect : endTurnEffects) {
            battleEffect.apply(firstAction.getActingTeam(), secondAction.getActingTeam());
        }
    }

    /** A sleeping monster can't move, not even on the turn it wakes up. A paralyzed one can't a quarter of the time. */
    private boolean canMove(Monster monster) {
        if (monster.getStatus() == Status.SLEEP) {
            System.out.println(monster.getNAME() + (monster.sleepThroughTurn() ? " woke up" : " is fast asleep"));
            return false;
        }
        if (monster.getStatus() == Status.PARALYSIS && Dice.chance(25)) {
            System.out.println(monster.getNAME() + " is fully paralyzed");
            return false;
        }
        return true;
    }

    private void executeAction(TurnAction turnAction, ArrayList<BattleEffect> endTurnEffects) {
        Team actingTeam = turnAction.getActingTeam();
        Team targetTeam = turnAction.getTargetTeam();

        if (!actionValidator.isLegal(turnAction)) {
            return;
        }

        if (turnAction.getAction() instanceof MoveBase && !canMove(actingTeam.activeMonster)) {
            return;
        }

        ActionResult actionResult = turnAction.getAction().execute(actingTeam.activeMonster, targetTeam.activeMonster);
        for (BattleEffect battleEffect : actionResult.getImmediateEffects()) {
            battleEffect.apply(actingTeam, targetTeam);
        }
        endTurnEffects.addAll(actionResult.getEndTurnEffects());
    }
}