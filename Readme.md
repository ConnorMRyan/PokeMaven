# PokeMaven

[![Tests](https://github.com/ConnorMRyan/PokeMaven/actions/workflows/tests.yml/badge.svg)](https://github.com/ConnorMRyan/PokeMaven/actions/workflows/tests.yml)

PokeMaven is a turn-based battle engine in Java that recreates generation 1 Pokémon battles. You play it from the command line, against the computer or a friend at the same keyboard. I started it in August 2020.

```
-_-_-NigiriMon-_-_-
1: Attack
2: Use item (2 Super Potions)
3: Switch Pokemon
4: Save and quit
----------------------
1
----pikachu----
------Moves-----
thunderbolt: Has 15 PP out of 15
quick-attack: Has 30 PP out of 30
slam: Has 20 PP out of 20
thunder-wave: Has 19 PP out of 20
----------------
0: Go back
1
pikachu did 95 to pidgeot with thunderbolt it was super effective!
pidgeot is fully paralyzed
--pikachu--
40 HP out of 141HP
-------------------
--pidgeot--
69 HP out of 189HP (paralysis)
-------------------
```

*Part of a real battle between the two starter teams.*

## How it works

- **Turns.** Attacks, items and switches are all a `BattleAction`. `TurnResolver` orders each turn's actions by priority and then speed, checks that each one is legal, and applies its effects. Burn and poison damage comes at the end of the turn.
- **The computer's choice.** `AI` estimates the average damage of each move it can use, counting type matchups, stats and accuracy. It usually picks the highest, but it also heals, uses status moves, and switches out of a bad matchup when a teammate would do much better.
- **Data.** `PokeData` downloads Pokémon and moves from [PokeAPI](https://pokeapi.co/) the first time they're needed and keeps them on disk. PokeAPI describes today's games, so the game looks up the older values it keeps: Chansey gets its 105 Special back, and Blizzard its 90% accuracy.
- **Saves.** Teams and unfinished battles are stored as JSON. A custom Gson adapter records each move's class, so it loads back as the right type.

## The browser version

[NigiriMon](https://connorryan.dev/nigirimon/) is a TypeScript port of this engine, with sushi instead of Pokémon. The Java code is the reference: the port is tested against 300 single attacks recorded from it, and all 300 match. [What those 300 tests couldn't see](https://connorryan.dev/notes/port/) covers two bugs they missed, since fixed here.

## Play it

You need Java 14 or newer and [Maven](https://maven.apache.org/).

```
git clone https://github.com/ConnorMRyan/PokeMaven.git
cd PokeMaven
mvn package
java -jar target/PokeMaven-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Run it from the `PokeMaven` folder, because that's where it looks for teams. For a quick battle, choose `2`, then enter `Red` for your team and `Blue` for the computer's.

To make your own team, choose `1`. You need the internet the first time you use each Pokémon or move.

## What's in it

- Generation 1 style damage: type matchups, same-type bonus, critical hits based on speed, and one Special stat
- Stats and move data from generation 1, where PokeAPI records them
- Turn order by priority, then speed
- Burns, poison, paralysis and sleep, and moves that change stats, heal, drain or cause recoil
- Switching, two Super Potions for each side, and saving a battle to finish later
- A team builder that takes Pokémon and moves by name or ID

## Still to do

- Freezing, confusion, flinching, and moves that change accuracy or evasion
- One-hit knockouts, moves that hit several times or take several turns, and moves that knock out the user. Explosion, for example, has no downside yet.
- A battle tower mode
- Saving teams to a database. The game doesn't use one today, but `DatabaseConnection` is a working example of how it would connect to PostgreSQL, with its settings in environment variables.

## Tests

`mvn test` runs them all. They don't need the internet, because a stand-in for PokeAPI runs inside the tests.

## More

PokeMaven is by [Connor Ryan](https://connorryan.dev).
