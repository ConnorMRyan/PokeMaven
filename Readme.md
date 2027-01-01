# PokeMaven

[![Tests](https://github.com/ConnorMRyan/PokeMaven/actions/workflows/tests.yml/badge.svg)](https://github.com/ConnorMRyan/PokeMaven/actions/workflows/tests.yml)

PokeMaven is a turn-based battle engine in Java that recreates generation 1 Pokémon battles. You play it from the command line, against the computer or a friend at the same keyboard. I started it in August 2020.

```
blastoise did 94 to charizard with surf it was super effective!
--charizard--
90 HP out of 184HP
-------------------
--blastoise--
70 HP out of 185HP
-------------------
-_-_-NigiriMon-_-_-
1: Attack
2: Use item
3: Switch Pokemon
4: Save and quit
----------------------
1
----charizard----
------Moves-----
flamethrower: Has 15 PP out of 15
wing-attack: Has 35 PP out of 35
slash: Has 20 PP out of 20
mega-punch: Has 20 PP out of 20
----------------
```

*Part of a real battle between the two starter teams.*

## How it works

- **Turns.** Attacks, items and switches are all a `BattleAction`. `TurnResolver` orders each turn's actions by priority and then speed, checks that each one is legal, and applies its effects. Burn damage comes at the end of the turn.
- **The computer's choice.** It estimates the average damage of each move it can use, counting type matchups, stats and accuracy, and picks the highest.
- **Data.** `PokeData` downloads Pokémon and moves from [PokeAPI](https://pokeapi.co/) the first time they're needed and keeps them on disk.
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
- Turn order by priority, then speed
- Switching, burn damage, and saving a battle to finish later
- A team builder that takes Pokémon and moves by name or ID

## Still to do

- Moves that don't do damage, such as Growl, can't be added to a team yet. Side effects, such as Flamethrower's chance to burn, are skipped.
- Teams don't start with any items, so "Use item" has no effect.
- One-hit knockouts, draining moves and moves that take several turns
- A battle tower mode
- Saving teams to a database. The game doesn't use one today, but `DatabaseConnection` is a working example of how it would connect to PostgreSQL, with its settings in environment variables.

## Tests

`mvn test` runs them all. They don't need the internet, because a stand-in for PokeAPI runs inside the tests.

## More

PokeMaven is by [Connor Ryan](https://connorryan.dev).
