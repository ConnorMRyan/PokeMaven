package ActionStuff.Move;

import ActionStuff.ActionResult;
import MonsterStuff.Monster;
import MonsterStuff.Status;
import Utils.Dice;
import Utils.Types;

/** A move that only leaves the target with a status, such as Thunder Wave. */
public class StatusMove extends MoveBase {
    private static final int LONGEST_SLEEP = 7;

    private final int accuracy;
    private final Status status;

    public StatusMove(String name, int type, int accuracy, int PP, Status status) {
        this.name = name;
        this.type = type;
        this.accuracy = accuracy;
        this.currentPP = PP;
        this.maxPP = PP;
        this.status = status;
    }

    @Override
    public ActionResult execute(Monster user, Monster target) {
        if (!canUse() || user.fainted) {
            return ActionResult.failed();
        }
        usePP();
        System.out.println(user.getNAME() + " used " + name);
        if (!canWorkOn(target)) {
            System.out.println("It doesn't affect " + target.getNAME());
            return ActionResult.failed();
        }
        if (!Dice.chance(accuracy)) {
            System.out.println("Sorry, " + name + " missed.");
            return ActionResult.failed();
        }
        inflict(status, target);
        return ActionResult.success();
    }

    public boolean canWorkOn(Monster target) {
        if (target.getStatus() != Status.NONE) {
            return false;
        }
        switch (status) {
            case POISON:
                return !target.isType(Types.POISON);
            case PARALYSIS:
                return !(type == Types.ELECTRIC && target.isType(Types.GROUND));
            default:
                return true;
        }
    }

    static void inflict(Status status, Monster target) {
        if (status == Status.SLEEP) {
            target.fallAsleep(1 + Dice.roll(LONGEST_SLEEP));
        } else {
            target.setStatus(status);
        }
        System.out.println(target.getNAME() + " " + describe(status));
    }

    private static String describe(Status status) {
        switch (status) {
            case BURN:
                return "was burned";
            case POISON:
                return "was poisoned";
            case PARALYSIS:
                return "is paralyzed and may not be able to move";
            default:
                return "fell asleep";
        }
    }

    /** It does no damage. The computer decides separately when a status is worth a turn. */
    @Override
    public double estimateEffect(Monster user, Monster defender) {
        return 0;
    }

    @Override
    public String toString() {
        return name;
    }
}
