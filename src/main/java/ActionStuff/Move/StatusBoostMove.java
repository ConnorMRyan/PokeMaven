package ActionStuff.Move;

import ActionStuff.ActionResult;
import MonsterStuff.Monster;
import Utils.Dice;

import java.util.Map;
import java.util.TreeMap;

/** A move that raises the user's stats or lowers the target's, such as Swords Dance or Growl. */
public class StatusBoostMove extends MoveBase {
    /** How many stages each stat changes by, under PokeAPI's names. */
    private final Map<String, Integer> statsMap;
    private final boolean targetOpp;
    private final int accuracy;

    public StatusBoostMove(String name, int accuracy, int PP, boolean targetOpp, Map<String, Integer> statsMap) {
        this.name = name;
        this.accuracy = accuracy;
        this.currentPP = PP;
        this.maxPP = PP;
        this.targetOpp = targetOpp;
        this.statsMap = new TreeMap<>(statsMap);
    }

    @Override
    public ActionResult execute(Monster user, Monster defender) {
        if (!canUse() || user.fainted) {
            return ActionResult.failed();
        }
        usePP();
        System.out.println(user.getNAME() + " used " + name);
        if (!Dice.chance(accuracy)) {
            System.out.println("Sorry, " + name + " missed.");
            return ActionResult.failed();
        }
        Monster target = targetOpp ? defender : user;
        statsMap.forEach((stat, by) -> change(target, stat, by));
        return ActionResult.success();
    }

    static void change(Monster target, String stat, int by) {
        boolean changed = target.changeStat(stat, by);
        String shown = stat.startsWith("special") ? "special" : stat;
        System.out.println(target.getNAME() + "'s " + shown + (!changed ? " won't change any more" : by > 0 ? " rose" : " fell"));
    }

    /** It does no damage. The computer decides separately when a boost is worth a turn. */
    @Override
    public double estimateEffect(Monster user, Monster defender) {
        return 0;
    }

    @Override
    public String toString() {
        return name;
    }
}
