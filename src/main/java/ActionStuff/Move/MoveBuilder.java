package ActionStuff.Move;

import GSONClasses.Move.Move;
import MonsterStuff.Status;
import Utils.Types;

import java.util.Map;

/** Turns a move from PokeAPI into one the game can play, with the numbers it had in generation 1. */
public class MoveBuilder {
    /** Recoil was a quarter of the damage for every move that had it. */
    private static final int RECOIL = -25;

    /** Returns null for a move that needs something the game doesn't have, such as evasion or knockouts. */
    public MoveBase getMoveBase(Move move) {
        if (move.getMeta() == null) {
            return null;
        }
        MoveBase built = build(move);
        if (built != null) {
            built.setPriority(move.getPriority());
        }
        return built;
    }

    private MoveBase build(Move move) {
        int type = Types.getType(move.getOriginalType());
        // PokeAPI gives no accuracy for moves that can't miss
        int accuracy = move.getOriginalAccuracy() == 0 ? 100 : move.getOriginalAccuracy();
        int pp = move.getOriginalPp();

        // PokeAPI has used both "damage+ailment" and "damage-ailment"
        switch (move.getMeta().getCategory().getName().replace('+', '-')) {
            case "damage":
            case "damage-ailment":
            case "damage-lower":
            case "damage-raise":
            case "damage-heal":
                return buildAttack(move, type, accuracy, pp);
            case "ailment":
                Status status = status(move);
                return status == null ? null : new StatusMove(move.getName(), type, accuracy, pp, status);
            case "net-good-stats":
                return buildBoost(move, accuracy, pp);
            case "heal":
                return new HealMove(move.getName(), pp, move.getMeta().getHealing());
            default:
                return null;
        }
    }

    private BattleMove buildAttack(Move move, int type, int accuracy, int pp) {
        if (move.getOriginalPower() == 0) {
            return null;
        }
        BattleMove attack = new BattleMove(move.getOriginalPower(), accuracy, type, pp, move.getName());
        int drain = move.getMeta().getDrain();
        attack.setDrain(drain < 0 ? RECOIL : drain);
        attack.setNeedsSleep(move.getName().equals("dream-eater"));
        Status status = status(move);
        if (status != null) {
            attack.setInflicts(status, move.getOriginalEffectChance(move.getMeta().getAilment_chance()));
        }
        move.getStatChangesByName().forEach((stat, by) -> {
            if (by < 0 && isSupported(stat) && move.getMeta().getStat_chance() > 0 && !targetsUser(move)) {
                attack.setLowers(stat, move.getOriginalEffectChance(move.getMeta().getStat_chance()));
            }
        });
        return attack;
    }

    private StatusBoostMove buildBoost(Move move, int accuracy, int pp) {
        Map<String, Integer> changes = move.getStatChangesByName();
        if (move.getName().equals("growth")) {
            // It didn't raise attack until later
            changes.remove("attack");
        }
        if (changes.isEmpty() || !changes.keySet().stream().allMatch(MoveBuilder::isSupported)) {
            return null;
        }
        return new StatusBoostMove(move.getName(), accuracy, pp, !targetsUser(move), changes);
    }

    private static boolean targetsUser(Move move) {
        return move.getTarget() != null && move.getTarget().getName().startsWith("user");
    }

    private static boolean isSupported(String stat) {
        return !stat.equals("accuracy") && !stat.equals("evasion");
    }

    /** The status a move can leave behind, or null if it has none or the game doesn't have it, such as freezing. */
    private static Status status(Move move) {
        if (move.getMeta().getAilment() == null) {
            return null;
        }
        switch (move.getMeta().getAilment().getName()) {
            case "burn":
                return Status.BURN;
            case "paralysis":
                return Status.PARALYSIS;
            case "poison":
                return Status.POISON;
            case "sleep":
                return Status.SLEEP;
            default:
                return null;
        }
    }
}
