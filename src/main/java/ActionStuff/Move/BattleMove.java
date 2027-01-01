package ActionStuff.Move;

import ActionStuff.ActionResult;
import BattleStuff.ApplyStatusEffect;
import MonsterStuff.Monster;
import MonsterStuff.Status;
import Utils.Types;

import java.util.Random;
import java.util.Scanner;
import java.util.stream.IntStream;

/**
 * Represents a battle move used in combat, derived from the base class MoveBase.
 * This class encapsulates details about a move's power, accuracy, type, and current/max PP,
 * and handles the execution of the move in combat scenarios including damage calculation,
 * critical hit determination, and type effectiveness.
 */

public class BattleMove extends MoveBase {
  private static final String CLASS_META_KEY = "BattleMove";
  /** Damage is multiplied by a random 217 to 254, divided by 255. */
  private static final double AVERAGE_ROLL = (217 + 254) / 2.;
  private static Random rng = new Random();

  int power;
  int accuracy;
  private boolean inflictsBurn;

  public BattleMove(){}

  /**
   * Constructs a new BattleMove object by parsing a comma-separated string containing move parameters
   * such as name, power, accuracy, type, and current PP.
   *
   * @param moveString the comma-separated string representing the move's attributes. The format should be:
   *                   "name,power,accuracy,type,currentPP", where:
   *                   - name: The name of the move (String).
   *                   - power: The power level of the move (int).
   *                   - accuracy: The accuracy percentage of the move (int).
   *                   - type: The type of the move (int).
   *                   - currentPP: The current power points (PP) of the move (int).
   */


  public BattleMove(String moveString) {
    Scanner in = new Scanner(moveString);
    in.useDelimiter(",");
    name = in.next();
    this.power = in.nextInt();
    this.accuracy = in.nextInt();
    this.type = in.nextInt();
    this.currentPP = in.nextInt();
    this.maxPP = this.currentPP;
  }



  public BattleMove(int power, int accuracy, int type, int PP, String moveName) {
    this.power = power;
    this.accuracy = accuracy;
    name = moveName;
    this.type = type;
    this.currentPP = PP;
    this.maxPP = PP;
    this.inflictsBurn = false;
  }

  public BattleMove setInflictsBurn(boolean inflictsBurn) {
    this.inflictsBurn = inflictsBurn;
    return this;
  }

  public static void setRandomSeed(long seed) {
    rng = new Random(seed);
  }

  public static void resetRandom() {
    rng = new Random();
  }


  /**
   * Executes the battle move from the perspective of the user against the target.
   * Calculates damage based on user stats, target stats, crit chance, damage modifiers, and move type.
   * Applies damage or outputs a miss message if the move fails to hit.
   * Reduces the move's remaining PP after execution.
   *
   * @param user   the monster initiating the move, whose stats and level affect attack calculations.
   * @param target the monster being targeted by the move, whose stats affect damage mitigation.
   */
  @Override
  public ActionResult execute(Monster user, Monster target) {
    if (!canUse() || user.fainted) {
      return ActionResult.failed();
    }
    if (isAHit()) {
      double modifier = getModifier(user, target);
      int crit = 1;
      boolean isCrit = isACrit(user);
      if (isCrit) {
        crit = 2;
      }
      if (IntStream.of(Types.physical).anyMatch(x -> x == type)) {
        int damage =
                (int)
                        Math.round(
                                ((((((2 * user.getLEVEL() * crit) / 5.) + 2)
                                        * this.getPower()
                                        * (user.getEffectiveATK() / (double) target.getEffectiveDEF()))
                                        / 50
                                        + 2)
                                        * modifier));
        System.out.print(
                user.getNAME()
                        + " did "
                        + damage
                        + " to "
                        + target.getNAME()
                        + " with "
                        + name
                        + " it was "
                        + superEffective(type, target));
        if (isCrit) {
          System.out.print(" and it was a crit" + "\n");
        }

        target.takeDamage(damage);
      }
      if (IntStream.of(Types.special).anyMatch(x -> x == type)) {
        int damage =
                (int)
                        Math.round(
                                ((((((2 * user.getLEVEL() * crit) / 5.) + 2)
                                        * this.getPower()
                                        * (user.getEffectiveSPC() / (double) target.getEffectiveSPC()))
                                        / 50
                                        + 2)
                                        * modifier));
        System.out.print(
                user.getNAME()
                        + " did "
                        + damage
                        + " to "
                        + target.getNAME()
                        + " with "
                        + name
                        + " it was "
                        + superEffective(type, target));
        if (isCrit) {
          System.out.print(" and it was a crit");
        }
        target.takeDamage(damage);
      }
      System.out.println();
      ActionResult actionResult = ActionResult.success();
      if (inflictsBurn) {
        actionResult.addImmediateEffect(new ApplyStatusEffect(true, Status.BURN));
      }
      usePP();
      return actionResult;
    } else {
      System.out.println("Sorry, " + name + " missed.");
      usePP();
      return ActionResult.failed();
    }
  }

  /**
   * The damage this move does on average without a critical hit, counting how often it lands.
   */
  @Override
  public double estimateEffect(Monster user, Monster target) {
    boolean physical = IntStream.of(Types.physical).anyMatch(x -> x == type);
    double attack = physical ? user.getEffectiveATK() : user.getEffectiveSPC();
    double defense = physical ? target.getEffectiveDEF() : target.getEffectiveSPC();
    double base = ((2 * user.getLEVEL()) / 5. + 2) * power * (attack / defense) / 50 + 2;
    return base * typeModifier(user, target) * (AVERAGE_ROLL / 255) * accuracy / 100;
  }

  /**
   * Calculates the damage modifier based on RNG, typing and if STAB is applied.
   *
   * @param user
   * @param defender
   * @return
   */

  private double getModifier(Monster user, Monster defender) {
    int val = rng.nextInt(38);
    return ((217 + val) / 255.) * typeModifier(user, defender);
  }

  /** The same-type bonus and the type matchup. */
  private double typeModifier(Monster user, Monster defender) {
    double STAB = 1;
    if (user.getType1() == type || user.getType2() == type) {
      STAB = 1.5;
    }
    return STAB
            * Types.TYPE_EFFECTIVNESS[type][defender.getType1()]
            * Types.TYPE_EFFECTIVNESS[type][defender.getType2()];
  }

  private boolean isAHit() {
    int val = rng.nextInt(256);
    int target = (accuracy * 256) / 100;
    return val < target;
  }

  private boolean isACrit(Monster user) {
    int tVal = user.getSPD() / 2;
    int target = rng.nextInt(256);
    int critNum = Math.min(255, tVal);
    return target < critNum;
  }

  @Override
  public String toString() {
    return name;
  }

  public String fancyString() {
    return "Move{"
            + "power="
            + power
            + ", accuracy="
            + accuracy
            + ", moveName='"
            + name
            + '\''
            + ", type="
            + Types.typeName(type)
            + +'}';
  }

  public int getAccuracy() {
    return accuracy;
  }

  public int getPower() {
    return power;
  }

  public void usePP() {
    super.usePP();
  }

  public int getCurrentPP() {
    return currentPP;
  }

  public int getMaxPP() {
    return maxPP;
  }

  public int getType() {
    return type;
  }

  public String getMoveName() {
    return name;
  }

  @Override
  public int getPriority() {
    return priority;
  }

  public String printMove() {
    return "0 \n"
            + this.name
            + ","
            + this.power
            + ","
            + this.accuracy
            + ","
            + this.type
            + ","
            + this.currentPP
            + ","
            + "\n";
  }

  static String superEffective(int typeOne, Monster def) {
    double effectiveness = Types.TYPE_EFFECTIVNESS[typeOne][def.getType1()] * Types.TYPE_EFFECTIVNESS[typeOne][def.getType2()];
    if (effectiveness == 0) {
      return "ineffective";
    } else if (effectiveness == .5) {
      return "not very effective";
    } else if (effectiveness == 1) {
      return "normally effective";
    } else if (effectiveness >= 2) {
      return "super effective!";
    } else {
      return "something broke";
    }
}
}
