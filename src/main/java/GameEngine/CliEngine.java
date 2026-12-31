package GameEngine;

import BattleStuff.Team;
import MonsterStuff.Monster;
import org.jetbrains.annotations.NotNull;

import java.util.Scanner;


public class CliEngine {
    Scanner in = new Scanner(System.in);

    int chooseMon(@NotNull Team team) {
        System.out.println("Which pokemon would you like to switch to?");
        for (int i = 0; i < team.numPokemon(); i++) {
            System.out.println((i + 1) + ":- " + team.getMonster(i));
        }
        return in.nextInt() - 1;
    }

    void printBattleMenu() {
        System.out.println("-_-_-NigiriMon-_-_-");
        System.out.println("1: Attack");
        System.out.println("2: Use item");
        System.out.println("3: Switch Pokemon");
        System.out.println("----------------------");
    }

    void clearScreen() {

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

    void displayAttacks(Monster monster) {

        System.out.println("----" + monster.getNAME() + "----");
        System.out.println("------Moves-----");
        monster.getMovesList().forEach(moveBase -> System.out.println(
                moveBase.name+ " Has "
                + moveBase.getCurrentPP() + " PP out of "
                + moveBase.getMaxPP()));
        System.out.println("----------------");
    }


}
