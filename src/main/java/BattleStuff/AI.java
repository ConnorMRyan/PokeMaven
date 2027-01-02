package BattleStuff;

import ActionStuff.BattleAction;
import ActionStuff.Item.HealingItem;
import ActionStuff.Move.BattleMove;
import ActionStuff.Move.HealMove;
import ActionStuff.Move.MoveBase;
import ActionStuff.Move.StatusBoostMove;
import ActionStuff.Move.StatusMove;
import ActionStuff.SwitchMonster;
import MonsterStuff.Monster;
import Utils.Dice;

/** Plays for the computer. NigiriMon, the browser version, makes its choices the same way. */
public class AI {
    /** How much better another monster's matchup has to be, since switching gives the other side a free hit. */
    private static final double SWITCH_GAIN = 0.2;

    public static BattleAction chooseAction(Team team, Team rival) {
        Monster user = team.activeMonster;
        Monster target = rival.activeMonster;
        MoveBase strongest = chooseMove(user, target);
        if (strongest.estimateEffect(user, target) >= target.getCurrentHp()) {
            return strongest;
        }

        int better = betterMatchup(team, target);
        if (better >= 0) {
            return new SwitchMonster(team, better);
        }

        double health = user.getCurrentHp() / (double) user.getTOTAL_HP();
        HealingItem potion = HealingItem.superPotion(team);
        if (health < 0.3 && potion.canUse(user)) {
            return potion;
        }
        for (MoveBase move : user.getMovesList()) {
            if (move.canUse() && isWorthATurn(move, health, target)) {
                return move;
            }
        }
        return strongest;
    }

    private static boolean isWorthATurn(MoveBase move, double health, Monster target) {
        if (move instanceof HealMove) {
            return health < 0.5 && Dice.chance(50);
        }
        // A status is worth a turn more often than a boost, because it can't be stacked
        if (move instanceof StatusMove) {
            return health > 0.7 && ((StatusMove) move).canWorkOn(target) && Dice.chance(50);
        }
        return move instanceof StatusBoostMove && health > 0.7 && Dice.chance(25);
    }

    /** Picks the usable move with the highest estimate, or Struggle with none left. */
    static MoveBase chooseMove(Monster user, Monster target) {
        MoveBase best = null;
        double bestEffect = Double.NEGATIVE_INFINITY;
        for (MoveBase move : user.getMovesList()) {
            double effect = move.estimateEffect(user, target);
            if (move.canUse() && effect > bestEffect) {
                best = move;
                bestEffect = effect;
            }
        }
        return best != null ? best : BattleMove.struggle();
    }

    private static double bestDamage(Monster user, Monster target) {
        return chooseMove(user, target).estimateEffect(user, target);
    }

    /** How much better one monster's best move is than the other's, as a share of health. */
    private static double matchup(Monster a, Monster b) {
        return bestDamage(a, b) / b.getTOTAL_HP() - bestDamage(b, a) / a.getTOTAL_HP();
    }

    /**
     * Who to send in for a monster in a bad matchup, or -1 to stay. They have to do much better, and be able to
     * take a hit on the way in.
     */
    private static int betterMatchup(Team team, Monster target) {
        double now = matchup(team.activeMonster, target);
        if (now > 0) {
            return -1;
        }
        int best = -1;
        double bestGain = SWITCH_GAIN;
        for (int i = 0; i < team.numPokemon(); i++) {
            Monster monster = team.getMonster(i);
            if (monster == team.activeMonster || monster.getCurrentHp() <= 2 * bestDamage(target, monster)) {
                continue;
            }
            double gain = matchup(monster, target) - now;
            if (gain > bestGain) {
                best = i;
                bestGain = gain;
            }
        }
        return best;
    }

    /** The monster whose best move does the most to the target. */
    static int chooseReplacement(Team team, Monster target) {
        int best = -1;
        double bestEffect = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < team.numPokemon(); i++) {
            Monster monster = team.getMonster(i);
            if (!monster.fainted && bestDamage(monster, target) > bestEffect) {
                best = i;
                bestEffect = bestDamage(monster, target);
            }
        }
        return best;
    }
}
