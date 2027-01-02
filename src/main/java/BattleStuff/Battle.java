package BattleStuff;

import ActionStuff.BattleAction;
import ActionStuff.Item.HealingItem;
import ActionStuff.Move.MoveBase;
import ActionStuff.SwitchMonster;
import MonsterStuff.Monster;
import Utils.Input;
import org.jetbrains.annotations.NotNull;

import java.util.Scanner;

public class Battle {
    Team teamOne;
    Team teamTwo;
    int activeID = 1;
    Team activeTeam;
    Team inactiveTeam;
    private final TurnResolver turnResolver = new TurnResolver();
    private final Scanner in = new Scanner(System.in);
    private boolean versusAi;
    private boolean saveRequested = false;
    private String saveFileName;

    private void prepareBattle(Team teamOne, Team teamTwo){
        this.teamOne = teamOne;
        this.teamTwo = teamTwo;
    }

    public Battle(Team teamOne, Team teamTwo) {
        initializeNewBattle(teamOne, teamTwo, false);
        runBattle();
    }

    public Battle(Team teamOne, Team teamTwo, Boolean multiplayer) {
        if (!Boolean.TRUE.equals(multiplayer)) {
            throw new IllegalArgumentException("Use Battle(Team, Team) for multiplayer battles.");
        }
        initializeNewBattle(teamOne, teamTwo, true);
        runBattle();
    }

    private Battle(BattleState battleState) {
        prepareBattle(battleState.getTeamOne(), battleState.getTeamTwo());
        this.versusAi = battleState.isVersusAi();
        this.teamOne.setActiveMonsterByIndex(battleState.getTeamOneActiveIndex());
        this.teamTwo.setActiveMonsterByIndex(battleState.getTeamTwoActiveIndex());
        // A battle always resumes at the start of a turn. What player one had chosen isn't saved.
        refreshActiveTeamPointers();
    }

    public static Battle fromState(BattleState battleState) {
        return new Battle(battleState);
    }

    private void initializeNewBattle(Team teamOne, Team teamTwo, boolean versusAi) {
        prepareBattle(teamOne, teamTwo);
        this.versusAi = versusAi;
        teamOne.setActiveMonster();
        teamTwo.setActiveMonster();
        this.activeID = 1;
        refreshActiveTeamPointers();
    }

    private void refreshActiveTeamPointers() {
        if (activeID == 1) {
            activeTeam = teamOne;
            inactiveTeam = teamTwo;
        } else {
            activeTeam = teamTwo;
            inactiveTeam = teamOne;
        }
    }

    public void runBattle() {
        while (checkLost()) {
            if (versusAi) {
                BattleAction playerAction = battleTurn();
                if (saveRequested) {
                    saveAndExit();
                    return;
                }
                BattleAction aiAction = compTurn();
                turnResolver.resolveTurn(
                        new TurnAction(activeTeam, inactiveTeam, playerAction),
                        new TurnAction(inactiveTeam, activeTeam, aiAction)
                );
            } else {
                announceTurn();
                BattleAction playerOne = battleTurn();
                if (saveRequested) {
                    saveAndExit();
                    return;
                }
                switchActive();
                announceTurn();
                BattleAction playerTwo = battleTurn();
                if (saveRequested) {
                    saveAndExit();
                    return;
                }
                switchActive();

                turnResolver.resolveTurn(
                        new TurnAction(teamOne, teamTwo, playerOne),
                        new TurnAction(teamTwo, teamOne, playerTwo)
                );
            }

            displayHP(teamOne.activeMonster);
            displayHP(teamTwo.activeMonster);
            if (checkLost()) {
                replaceFainted(teamOne, teamTwo, false);
                replaceFainted(teamTwo, teamOne, versusAi);
            }
        }
        printWinner();
    }

    public boolean isVersusAi() {
        return versusAi;
    }

    private void saveAndExit() {
        try {
            BattleSaveManager.saveBattle(this, saveFileName);
            System.out.println("Battle saved to " + saveFileName + ".json");
        } catch (Exception e) {
            System.err.println("Could not save battle: " + e.getMessage());
        }
    }

    private void printWinner() {
        if (teamOne.canContinue()) {
            System.out.println(teamOne.trainerName + " Won!");
        }
        if (teamTwo.canContinue()) {
            System.out.println(teamTwo.trainerName + " Won!");
        }
    }

    boolean checkLost() {
        // check if both teams can continue, if they can the battle hasn't been won yet.
        return (teamOne.canContinue() && teamTwo.canContinue());
    }

    private void announceTurn() {
        System.out.println(activeTeam.trainerName + ", it's your turn.");
    }

    /** Fills the place of a fainted monster, which doesn't use up a turn. */
    private void replaceFainted(Team team, Team rival, boolean computer) {
        if (!team.activeMonster.fainted) {
            return;
        }
        int index;
        if (computer) {
            index = chooseReplacement(team, rival.activeMonster);
        } else {
            System.out.println(team.trainerName + ", " + team.activeMonster.getNAME() + " fainted.");
            do {
                index = changePokemon(team);
            } while (!canSendOut(team, index));
        }
        team.sendOut(index);
        System.out.println(team.trainerName + " sent out " + team.activeMonster.getNAME() + ".");
    }

    /** The monster whose best move does the most to the target. */
    static int chooseReplacement(Team team, Monster target) {
        int best = -1;
        double bestEffect = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < team.numPokemon(); i++) {
            Monster monster = team.getMonster(i);
            if (monster.fainted) {
                continue;
            }
            double effect = chooseMove(monster, target).estimateEffect(monster, target);
            if (best == -1 || effect > bestEffect) {
                best = i;
                bestEffect = effect;
            }
        }
        return best;
    }

    private boolean canSendOut(Team team, int index) {
        if (new SwitchMonster(team, index).isValid(team.activeMonster)) {
            return true;
        }
        System.out.println("Sorry, that one can't be sent out.");
        return false;
    }

    BattleAction compTurn() {
        return chooseMove(inactiveTeam.activeMonster, activeTeam.activeMonster);
    }

    /** Picks the usable move with the highest estimate. With none left, the first move is tried and fails. */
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
        return best != null ? best : user.getMove(0);
    }

    void displayHP(Monster monster) {
        System.out.println("--" + monster.getNAME() + "--");
        System.out.println(
                monster.getCurrentHp()
                        + " HP out of "
                        + monster.getTOTAL_HP()
                        + "HP");
        System.out.println("-------------------");

    }

//    void displayAttacks() {
//
//        System.out.println("----" + activeTeam.activeMonster.getNAME() + "----");
//        System.out.println("------Moves-----");
//        for (int i = 0; i < activeTeam.activeMonster.getMovesList().size(); i++) {
//            System.out.println((i + 1) + "- " + activeTeam.activeMonster.getMove(i) + " Has " + activeTeam.activeMonster.getMove(i).getCurrentPP() + " PP out of " + activeTeam.activeMonster.getMove(i).getMaxPP());
//        }
//        System.out.println("----------------");
//    }

    void switchActive() {
        if (activeID == 1) {
            activeID = 2;
            activeTeam = teamTwo;
            inactiveTeam = teamOne;
        } else {
            activeID = 1;
            activeTeam = teamOne;
            inactiveTeam = teamTwo;
        }
    }

    //int getMenuItem(int menuMax) {
    // if (menuItem > 0 && menuItem < menuMax) {
    // return menuItem - 1;
    // }
    // System.out.println("Sorry, not a valid input");
    // return getMenuItem(menuMax);
    // }

    BattleAction battleTurn() {
        printBattleMenu();
        int choice = Input.readNumber(in) - 1;
        if (choice == 0) {
            displayAttacks(activeTeam.activeMonster);
            System.out.println("0: Go back");
            MoveBase move = getMove();
            return move != null ? move : battleTurn();
        }
        if (choice == 1) {
            HealingItem potion = new HealingItem(activeTeam, "Potion", 20);
            if (potion.canUse(activeTeam.activeMonster)) {
                return potion;
            }
            System.out.println("Sorry, you can't use a Potion now.");
            return battleTurn();
        }
        if (choice == 2) {
            System.out.println("0: Go back");
            int index = changePokemon(activeTeam);
            return index >= 0 && canSendOut(activeTeam, index) ? new SwitchMonster(activeTeam, index) : battleTurn();
        }
        if (choice == 3) {
            System.out.println("Enter save name:");
            saveFileName = in.next();
            saveRequested = true;
            return activeTeam.getBattleAction();
        }
        System.out.println("Sorry, not a valid input");
        return battleTurn();
    }

    void printBattleMenu() {
        System.out.println("-_-_-NigiriMon-_-_-");
        System.out.println("1: Attack");
        System.out.println("2: Use item");
        System.out.println("3: Switch Pokemon");
        System.out.println("4: Save and quit");
        System.out.println("----------------------");
    }

    /** The move the player picks, or null to go back. */
    private MoveBase getMove() {
        int moveNum = Input.readNumber(in) - 1;
        if (moveNum == -1) {
            return null;
        }
        if (moveNum < 0 || moveNum >= activeTeam.activeMonster.getMovesList().size()) {
            System.out.println("Sorry, not a valid move");
            return getMove();
        }
        MoveBase move = activeTeam.activeMonster.getMove(moveNum);
        if (!move.canUse() && activeTeam.activeMonster.getMovesList().stream().anyMatch(MoveBase::canUse)) {
            System.out.println("Sorry, " + move.name + " is out of PP");
            return getMove();
        }
        return move;
    }

    void displayAttacks(Monster monster) {

        System.out.println("----" + monster.getNAME() + "----");
        System.out.println("------Moves-----");
        monster.getMovesList().forEach(moveBase -> System.out.println(
                moveBase.name+ ": Has "
                        + moveBase.getCurrentPP() + " PP out of "
                        + moveBase.getMaxPP())
        );

        System.out.println("----------------");
    }

    int changePokemon(@NotNull Team team) {
        System.out.println("Which pokemon would you like to switch to?");
        for (int i = 0; i < team.numPokemon(); i++) {
            System.out.println((i + 1) + ":- " + team.getMonster(i));
        }
        return Input.readNumber(in) - 1;
    }
}
