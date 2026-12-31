package ActionStuff;

import BattleStuff.BattleEffect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ActionResult {
    private final boolean success;
    private final List<BattleEffect> immediateEffects;
    private final List<BattleEffect> endTurnEffects;

    private ActionResult(boolean success, List<BattleEffect> immediateEffects, List<BattleEffect> endTurnEffects) {
        this.success = success;
        this.immediateEffects = immediateEffects;
        this.endTurnEffects = endTurnEffects;
    }

    public static ActionResult success() {
        return new ActionResult(true, new ArrayList<>(), new ArrayList<>());
    }

    public static ActionResult failed() {
        return new ActionResult(false, new ArrayList<>(), new ArrayList<>());
    }

    public ActionResult addImmediateEffect(BattleEffect effect) {
        this.immediateEffects.add(effect);
        return this;
    }

    public ActionResult addEndTurnEffect(BattleEffect effect) {
        this.endTurnEffects.add(effect);
        return this;
    }

    public boolean isSuccess() {
        return success;
    }

    public List<BattleEffect> getImmediateEffects() {
        return Collections.unmodifiableList(immediateEffects);
    }

    public List<BattleEffect> getEndTurnEffects() {
        return Collections.unmodifiableList(endTurnEffects);
    }
}