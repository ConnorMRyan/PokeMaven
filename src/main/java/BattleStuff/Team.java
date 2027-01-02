package BattleStuff;

import ActionStuff.BattleAction;
import MonsterStuff.Monster;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

/**
 * A class that represents the team, stores the name and a list with each of the trainer's monsters.
 * The active monster is whatever monster is currently 'out'.
 */

public class Team {
    String trainerName;
    ArrayList<Monster> teamList = new ArrayList<>();
    private final Map<String, Integer> inventory = new HashMap<>();
    public Monster activeMonster;

    /** Used by Gson, so that teams saved before inventories existed still get an empty one. */
    private Team() {
    }

    public Team(String trainerName) {
        this.trainerName = trainerName;
    }

    @Override
    public String toString() {
        return "PokeMav.BattleStuff.Team{"
                + "trainerName='"
                + trainerName
                + '\''
                + ", teamList="
                + teamList
                + ", activeMonster="
                + activeMonster
                + '}';
    }

    public void addMonster(Monster monster) {
        if (teamList.size() < 6) {
            this.teamList.add(monster);
        } else {
            System.err.println("You can only have 6 pokemon");
        }
    }

    public ArrayList<Monster> getTeamList() {
        return teamList;
    }

    void removeMonster(int ID) {
        teamList.remove(ID);
    }

    /** Sends out the first monster that can still fight. */
    public void setActiveMonster() {
        for (Monster monster : teamList) {
            if (!monster.fainted) {
                activeMonster = monster;
                return;
            }
        }
    }

    /** Brings a monster into battle. Stat changes wear off. */
    public void sendOut(int index) {
        setActiveMonsterByIndex(index);
        activeMonster.resetStatMods();
    }

    public Monster getMonster(int id) {
        return teamList.get(id);
    }

    public int getActiveMonsterIndex() {
        // indexOf would mix up two of the same Pokemon, which count as equal
        for (int i = 0; i < teamList.size(); i++) {
            if (teamList.get(i) == activeMonster) {
                return i;
            }
        }
        return -1;
    }

    public void setActiveMonsterByIndex(int index) {
        if (index < 0 || index >= teamList.size()) {
            throw new IllegalArgumentException("Invalid active monster index: " + index);
        }
        activeMonster = teamList.get(index);
    }

    public boolean canContinue() {
        boolean canContinue = false;
        for (Monster monster : teamList) {
            canContinue = canContinue || !monster.fainted;
        }
        return canContinue;
    }

    public int numPokemon() {
        return teamList.size();
    }

    public BattleAction getBattleAction() {
        if (activeMonster == null || activeMonster.getMovesList().isEmpty()) {
            throw new IllegalStateException("Active monster must have at least one move.");
        }
        return activeMonster.getMove(0);
    }

    public String getTrainerName() {
        return trainerName;
    }

    public int countItem(String itemName) {
        return inventory.getOrDefault(itemName, 0);
    }

    public void addItem(String itemName, int quantity) {
        inventory.put(itemName, inventory.getOrDefault(itemName, 0) + quantity);
    }

    public boolean consumeItem(String itemName) {
        int currentQuantity = inventory.getOrDefault(itemName, 0);
        if (currentQuantity <= 0) {
            return false;
        }
        inventory.put(itemName, currentQuantity - 1);
        return true;
    }

    public boolean hasItem(String itemName) {
        return countItem(itemName) > 0;
    }
}
