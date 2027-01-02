package ActionStuff.Move;

import GSONClasses.Move.Move;
import Utils.Types;

public class MoveBuilder {

    int findMoveType(String cat) {
        // PokeAPI has used both "damage+ailment" and "damage-ailment"
        switch (cat.replace('+', '-')) {
            case ("damage"):
                return 0;
            case ("ailment"):
                return 1;
            case ("net-good-stats"):
                return 2;
            case ("heal"):
                return 3;
            case ("damage-ailment"):
                return 4;
            case ("swagger"):
                return 5;
            case ("damage-lower"):
                return 6;
            case ("damage-raise"):
                return 7;
            case ("damage-heal"):
                return 8;
            case ("ohko"):
                return 9;
            case ("whole-field-effect"):
                return 10;
            case ("field-effect"):
                return 11;
            case ("force-switch"):
                return 12;
            case ("unique"):
                return 13;
            default:
                return -1;
        }
    }

    public MoveBase getMoveBase(Move move){
        if (move.getMeta() == null) {
            return null;
        }
        int moveType = findMoveType(move.getMeta().getCategory().getName());

        switch (moveType) {
            case (0):
            case (4):
            case (6):
            case (7):
            case (8):
                // Moves that do damage. Side effects, such as a chance to burn, aren't applied yet.
                if (move.getPower() == 0) {
                    return null;
                }
                int type = Types.getType(move.getType().getName());
                // PokeAPI gives no accuracy for moves that can't miss
                int accuracy = move.getAccuracy() == 0 ? 100 : move.getAccuracy();
                BattleMove built = new BattleMove(move.getPower(), accuracy, type, move.getPp(), move.getName());
                built.setPriority(move.getPriority());
                return built;
            default:
                return null;
        }
    }
}
