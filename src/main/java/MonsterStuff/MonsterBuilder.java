package MonsterStuff;

import GSONClasses.Pokemon.Pokemon;
import GSONClasses.Pokemon.MetaType;
import Utils.PokeData;
import Utils.Types;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class MonsterBuilder {
    private static final int DEFAULT_LEVEL = 50;

    private final PokeData pokeData;

    public MonsterBuilder() {
        this(new PokeData());
    }

    public MonsterBuilder(PokeData pokeData) {
        this.pokeData = pokeData;
    }

    public Monster makeMonsterWithID(String id) throws IOException {
        return makeMonster(pokeData.getPokemon(id), 0, null);
    }

    public Monster makeMonsterWithID(String id, int Level) throws IOException {
        return makeMonster(pokeData.getPokemon(id), Level, null);
    }

    public Monster makeMonsterWithID(String id, int Level, String nick) throws IOException {
        return makeMonster(pokeData.getPokemon(id), Level, nick);
    }

    public Monster makeMonsterWithName(String name) throws IOException {
        return makeMonster(pokeData.getPokemon(name), 0, null);
    }

    public Monster makeMonsterWithName(String name, int Level) throws IOException {
        return makeMonster(pokeData.getPokemon(name), Level, null);
    }

    public Monster makeMonsterWithName(String name, int Level, String nick) throws IOException {
        return makeMonster(pokeData.getPokemon(name), Level, nick);
    }

    private Monster makeMonster(Pokemon pkmn, int lvl, String Nick) {
        // PokeAPI's order is HP, attack, defense, special attack, special defense, speed
        int HP = pkmn.getOriginalStat("hp", pkmn.getStats().get(0).getBase_stat());
        int ATK = pkmn.getOriginalStat("attack", pkmn.getStats().get(1).getBase_stat());
        int DEF = pkmn.getOriginalStat("defense", pkmn.getStats().get(2).getBase_stat());
        // Generation 1 had one Special, which wasn't always either of today's two
        int SPC = pkmn.getOriginalStat("special", pkmn.getStats().get(3).getBase_stat());
        int SPD = pkmn.getOriginalStat("speed", pkmn.getStats().get(5).getBase_stat());

        // Types added after generation 1 are left out. That gives the original typing: Magnemite is
        // just electric again, and Clefairy is normal.
        List<Integer> types = new ArrayList<>();
        for (MetaType type : pkmn.getTypes()) {
            int id = Types.getType(type.getType().getName());
            if (id != Types.NO_TYPE) {
                types.add(id);
            }
        }
        int TypeOne = types.isEmpty() ? Types.NORMAL : types.get(0);
        int TypeTwo = types.size() > 1 ? types.get(1) : Types.NO_TYPE;

        String species = pkmn.getName();
        int level = (lvl < 1) ? DEFAULT_LEVEL : lvl;
        String nickName = (Nick != null) ? Nick : species;

        return new Monster(HP, ATK, DEF, SPC, SPD, TypeOne, TypeTwo, level, nickName, species);
    }
}
