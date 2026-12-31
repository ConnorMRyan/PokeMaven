package BattleStuff;

import ActionStuff.ActionResult;
import ActionStuff.SwitchMonster;

import java.util.ArrayList;
import java.util.Comparator;

public class TurnResolver {
    private final ActionValidator actionValidator = new ActionValidator();

    public void resolveTurn(TurnAction firstAction, TurnAction secondAction) {
        ArrayList<TurnAction> actionQueue = new ArrayList<>();
        actionQueue.add(firstAction);
        actionQueue.add(secondAction);
        ArrayList<BattleEffect> endTurnEffects = new ArrayList<>();
        endTurnEffects.add(new BurnResidualEffect());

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

    private void executeAction(TurnAction turnAction, ArrayList<BattleEffect> endTurnEffects) {
        Team actingTeam = turnAction.getActingTeam();
        Team targetTeam = turnAction.getTargetTeam();

        if (!actionValidator.isLegal(turnAction)) {
            return;
        }

        ActionResult actionResult = turnAction.getAction().execute(actingTeam.activeMonster, targetTeam.activeMonster);
        for (BattleEffect battleEffect : actionResult.getImmediateEffects()) {
            battleEffect.apply(actingTeam, targetTeam);
        }
        endTurnEffects.addAll(actionResult.getEndTurnEffects());

        if (turnAction.getAction() instanceof SwitchMonster && actingTeam.canContinue()) {
            actingTeam.setActiveMonster();
        }

        if (targetTeam.activeMonster.fainted && targetTeam.canContinue()) {
            targetTeam.setActiveMonster();
        }
    }
}