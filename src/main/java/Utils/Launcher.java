package Utils;

import BattleStuff.Battle;
import BattleStuff.BattleSaveManager;
import BattleStuff.Team;
import TeamStuff.TeamBuilder;
import TeamStuff.TeamParser;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Scanner;

public class Launcher {

    private final Scanner in;

    public Launcher() {
        this.in = new Scanner(System.in);
    }

    public void Launch() {
        boolean running = true;
        while (running) {
            System.out.println("What would you like to do?");
            System.out.println("1- Build a team");
            System.out.println("2- Have a single player battle");
            System.out.println("3- Have a multiplayer battle");
            System.out.println("4- Resume saved battle");
            System.out.println("5 - Quit");
            if (in.hasNextInt()) {
                int choice = in.nextInt();
                switch (choice) {
                    case 1:
                        buildTeam();
                        break;
                    case 2:
                        singlePlayer();
                        break;
                    case 3:
                        multiPlayer();
                        break;
                    case 4:
                        resumeBattle();
                        break;
                    case 5:
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option, please choose 1-5.");
                }
            } else {
                in.next();
                System.out.println("Invalid option, please choose 1-5.");
            }
        }
        in.close();
        System.out.println("Thanks for playing");
    }

    private void buildTeam() {
        TeamBuilder teamBuilder = new TeamBuilder();
        try {
            teamBuilder.writeTeam();
        } catch (IOException e) {
            System.err.println("Could not build team: " + e.getMessage());
        }
    }


    void singlePlayer() {
        boolean validTeams = false;
        while (!validTeams) {
            try {
            System.out.println("Saved teams: " + TeamParser.savedTeams());
            System.out.println("Which team is yours?");
            Team myTeam = TeamParser.makeTeam(in.next());
            System.out.println("Which opponent would you like to play?");
            Team oppTeam = TeamParser.makeTeam(in.next());
            new Battle(myTeam, oppTeam, true);
                validTeams = true;
            } catch (FileNotFoundException e) {
                System.err.println("Sorry, there's no saved team with that name. Please try again.");
            }
        }
    }

    void multiPlayer() {
        boolean validTeams = false;
        while (!validTeams) {
            try {
            System.out.println("Saved teams: " + TeamParser.savedTeams());
            System.out.println("Which team is yours?");
            Team firstTeam = TeamParser.makeTeam(in.next());
            System.out.println("Which opponent would you like to play?");
            Team secTeam = TeamParser.makeTeam(in.next());
            new Battle(firstTeam, secTeam);
                validTeams = true;
            } catch (FileNotFoundException e) {
                System.err.println("Sorry, there's no saved team with that name. Please try again.");
            }
        }

    }

    void resumeBattle() {
        try {
            System.out.println("Enter save file name:");
            Battle battle = BattleSaveManager.loadBattle(in.next());
            battle.runBattle();
        } catch (Exception e) {
            System.err.println("Could not resume battle: " + e.getMessage());
        }
    }
}
