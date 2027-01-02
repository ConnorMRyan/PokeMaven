package TeamStuff;

import ActionStuff.Move.BattleMove;
import ActionStuff.Move.MoveBase;
import ActionStuff.Move.MoveBuilder;
import BattleStuff.Team;
import GSONClasses.Deserializers.MoveBaseAdapter;
import GSONClasses.Move.Move;
import MonsterStuff.Monster;
import MonsterStuff.MonsterBuilder;
import Utils.Input;
import Utils.PokeData;
import Utils.Types;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Scanner;

public class TeamBuilder {
    private Scanner tbScan;
    private final PokeData pokeData = new PokeData();
    Gson gson = new GsonBuilder().registerTypeAdapter(MoveBase.class, new MoveBaseAdapter()).create();


    /**
     * Creates a text file in the format required to make a team,
     */

    public TeamBuilder() {
        createScanner();
    }

    public void writeTeam() throws IOException {
        String user = getUsername();
        Team team = createTeam(user);
        File file = TeamParser.teamFile(user);
        file.getParentFile().mkdirs();
        try (FileWriter fileWriter = new FileWriter(file)) {
            fileWriter.write(gson.toJson(team, Team.class));
        }
        System.out.println("Saved your team to " + file.getPath());
    }

    Team createTeam(String user) throws IOException {
        Team team = new Team(user);
        int numPoke = numPokemon();
        for (int i = 0; i < numPoke; i++) {
            Monster monster = pickMonster();
            int numMoves = numMoves();
            for (int j = 0; j < numMoves; j++) {
                monster.addMove(pickMove());
            }
            team.addMonster(monster);
        }
        return team;
    }

    private Monster pickMonster() throws IOException {
        while (true) {
            try {
                return isUsingID() ? getPokeStringFromID() : getPokeStringFromName();
            } catch (FileNotFoundException e) {
                System.out.println("Sorry, there's no pokemon with that ID or name.");
            }
        }
    }

    private MoveBase pickMove() throws IOException {
        while (true) {
            try {
                MoveBase move = useAPIMove() ? pokeMovesID() : pokeMovesName();
                if (move != null) {
                    return move;
                }
                System.out.println("Sorry, that move doesn't work in this game yet. Please pick another.");
            } catch (FileNotFoundException e) {
                System.out.println("Sorry, there's no move with that ID or name.");
            }
        }
    }

    boolean validPokemon(String pokemon) {
        // TODO: 12/15/2021 add validation based on the new pokeJSONs
        return true;
    }
    boolean isUsingID(){
        System.out.println("Would you like to use the ID of a pokemon?");
        String ID =  tbScan.next();
        return ID.toUpperCase().charAt(0) == 'Y';
    }
    String getUsername() {
        System.out.println("What would you like as a username?");
        return tbScan.next();
    }

    int numPokemon() {
        System.out.println("How many pokemon would you like to create? [6 Max]");
        int numPokemon = Input.readNumber(tbScan);
        if (numPokemon > 0 && numPokemon <= 6) {
            return numPokemon;
        } else {
            System.out.println("Sorry you need at least 1 pokemon and can't have more than 6");
            return numPokemon();
        }
    }

    Monster getPokeStringFromID() throws IOException {
        // todo, validate user input;
        System.out.println("What is the DexNO of pokemon you want?");
        String dexNo = tbScan.next();
            int level = getLevel();
            String nick;
            if (hasNick()) {
                nick = getNick();
                return new MonsterBuilder().makeMonsterWithID(dexNo,level,nick);
            }
            return new MonsterBuilder().makeMonsterWithID(dexNo,level);
        }

    Monster getPokeStringFromName() throws IOException {
        // todo, validate user input;
        System.out.println("What is the species of pokemon you want?");
        String species = tbScan.next().toLowerCase();
        int level = getLevel();
        String nick;
        if (hasNick()) {
            nick = getNick();
            return new MonsterBuilder().makeMonsterWithName(species,level,nick);
        }
        return new MonsterBuilder().makeMonsterWithName(species,level);
    }

    boolean useAPIMove() {
        System.out.println("Would you like to use the ID to find the move? (y/N)");
        char val = tbScan.next().toUpperCase().charAt(0);
        if (val == 'Y') {
            return true;
        }
        if (val == 'N') {
            return false;
        } else {
            System.out.println("Sorry I didn't understand");
            return useAPIMove();
        }
    }

    int getLevel() {
        System.out.println("What level is the pokemon? [1-100]");
        int level = Input.readNumber(tbScan);
        if (level < 1 || level > 100) {
            System.out.println("Sorry, that's not a valid level.");
            return getLevel();
        }
        return level;
    }

    boolean hasNick() {
        System.out.println("Does the pokemon have a nickname? [y/N]");
        String hasNick = tbScan.next();
        return hasNick.toLowerCase().charAt(0) == 'y';
    }

    // todo consider adding nickname scanning for 'foul' language.
    public String getNick() {
        System.out.println("What is the pokemon's nickname?");
        return tbScan.next();
    }

    public void createScanner() {
        this.tbScan = new Scanner(System.in);
    }

    MoveBase pokeMovesID() throws IOException {
        System.out.println("What is the ID of your move?");
        int id = Input.readNumber(tbScan);
        Move move = pokeData.getMove(String.valueOf(id));
        MoveBuilder moveBuilder = new MoveBuilder();
        return moveBuilder.getMoveBase(move);
    }

    MoveBase pokeMovesName() throws IOException {
        System.out.println("What is the name of your move? Use dashes for spaces, like quick-attack.");
        String name = tbScan.next().toLowerCase();
        Move move = pokeData.getMove(name);
        MoveBuilder moveBuilder = new MoveBuilder();
        return moveBuilder.getMoveBase(move);
    }

    MoveBase pokemonMovesMan() {
        // This is an example move for rockthrow "50,90,12,15,RockThrow"
        System.out.println("What is the name of the move?");
        String movename = tbScan.next();
        System.out.println("What is the power of the move?");
        int pow = Input.readNumber(tbScan);
        System.out.println("What is the accuracy of the move?");
        int accuracy = Input.readNumber(tbScan);
        System.out.println("What is the type of the move?");
        int type = Types.getType(tbScan.next());
        System.out.println("How many PP does the move have?");
        int PP = Input.readNumber(tbScan);
        return new BattleMove(pow,accuracy,type,PP,movename);
    }

    int numMoves() {
        System.out.println("How many moves does this pokemon know?(1-4)");
        int numMoves = Input.readNumber(tbScan);
        if (numMoves < 1 || numMoves > 4) {
            System.out.println("Sorry you aren't allowed to have that many moves.");
            return numMoves();
        }
        return numMoves;
    }



}
