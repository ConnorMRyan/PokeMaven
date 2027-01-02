package ActionStuff.Move;

import ActionStuff.ActionResult;
import MonsterStuff.Monster;
import MonsterStuff.Status;
import Utils.Dice;
import Utils.Types;

import java.util.Scanner;
import java.util.stream.IntStream;

/**
 * Represents a battle move used in combat, derived from the base class MoveBase.
 * This class encapsulates details about a move's power, accuracy, type, and current/max PP,
 * and handles the execution of the move in combat scenarios including damage calculation,
 * critical hit determination, and type effectiveness.
 */

public class BattleMove extends MoveBase {
  /** Damage is multiplied by a random 217 to 254, divided by 255. */
  private static final double AVERAGE_ROLL = (217 + 254) / 2.;
  int power;
  int accuracy;
  /** A status the target may be left with, a stat of the target's that may drop, and how often either happens. */
  private Status inflicts;
  private String lowers;
  private int effectChance;
  /** The percentage of the damage that the user gets back. Below zero, the user takes it as recoil. */
  private int drain;
  /** Dream Eater only works on a sleeping target. */
  private boolean needsSleep;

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
  }

  /** What a monster does once all of its moves are out of PP. */
  public static BattleMove struggle() {
    return new BattleMove(50, 100, Types.NO_TYPE, 1, "struggle").setDrain(-50);
  }

  public BattleMove setInflicts(Status status, int chance) {
    this.inflicts = status;
    this.effectChance = chance;
    return this;
  }

  public BattleMove setLowers(String stat, int chance) {
    this.lowers = stat;
    this.effectChance = chance;
    return this;
  }

  public BattleMove setDrain(int drain) {
    this.drain = drain;
    return this;
  }

  public BattleMove setNeedsSleep(boolean needsSleep) {
    this.needsSleep = needsSleep;
    return this;
  }

  public static void setRandomSeed(long seed) {
    Dice.setSeed(seed);
  }

  public static void resetRandom() {
    Dice.reset();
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
    usePP();
    if (!worksOn(target)) {
      System.out.println("It doesn't affect " + target.getNAME());
      return ActionResult.failed();
    }
    if (!isAHit()) {
      System.out.println("Sorry, " + name + " missed.");
      return ActionResult.failed();
    }
    double modifier = getModifier(user, target);
    boolean isCrit = isACrit(user);
    int damage = (int) Math.round(baseDamage(user, target, isCrit ? 2 : 1) * modifier);
    System.out.println(
            user.getNAME()
                    + " did "
                    + damage
                    + " to "
                    + target.getNAME()
                    + " with "
                    + name
                    + " it was "
                    + superEffective(type, target)
                    + (isCrit ? " and it was a crit" : ""));
    int dealt = Math.min(damage, target.getCurrentHp());
    target.takeDamage(damage);
    if (modifier > 0) {
      applySideEffects(user, target, dealt);
    }
    return ActionResult.success();
  }

  /** What the move does besides damage. */
  private void applySideEffects(Monster user, Monster target, int dealt) {
    if (drain > 0) {
      user.heal(Math.max(1, dealt * drain / 100));
      System.out.println(user.getNAME() + " drained some health");
    } else if (drain < 0) {
      user.takeDamage(Math.max(1, dealt * -drain / 100));
      System.out.println(user.getNAME() + " was hurt by the recoil");
    }
    // In generation 1, a side effect never sticks to a target of the move's own type
    if (target.isFainted() || target.isType(type)) {
      return;
    }
    if (inflicts != null && target.getStatus() == Status.NONE && Dice.chance(effectChance)) {
      StatusMove.inflict(inflicts, target);
    }
    if (lowers != null && Dice.chance(effectChance)) {
      StatusBoostMove.change(target, lowers, -1);
    }
  }

  private boolean worksOn(Monster target) {
    return !needsSleep || target.getStatus() == Status.SLEEP;
  }

  /** Damage before the random roll, the same-type bonus and the matchup. */
  private double baseDamage(Monster user, Monster target, int crit) {
    boolean physical = IntStream.of(Types.physical).anyMatch(x -> x == type);
    double attack = physical ? user.getEffectiveATK() : user.getEffectiveSPC();
    double defense = physical ? target.getEffectiveDEF() : target.getEffectiveSPC();
    return ((2 * user.getLEVEL() * crit) / 5. + 2) * power * (attack / defense) / 50 + 2;
  }

  /**
   * The damage this move does on average without a critical hit, counting how often it lands.
   */
  @Override
  public double estimateEffect(Monster user, Monster target) {
    if (!worksOn(target)) {
      return 0;
    }
    double base = baseDamage(user, target, 1);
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
    int val = Dice.roll(38);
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
    int val = Dice.roll(256);
    int target = (accuracy * 256) / 100;
    return val < target;
  }

  private boolean isACrit(Monster user) {
    int tVal = user.getSPD() / 2;
    int target = Dice.roll(256);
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

  static String superEffective(int typeOne, Monster def) {
    double effectiveness = Types.TYPE_EFFECTIVNESS[typeOne][def.getType1()] * Types.TYPE_EFFECTIVNESS[typeOne][def.getType2()];
    if (effectiveness == 0) {
      return "ineffective";
    } else if (effectiveness < 1) {
      return "not very effective";
    } else if (effectiveness == 1) {
      return "normally effective";
    } else {
      return "super effective!";
    }
}
}
