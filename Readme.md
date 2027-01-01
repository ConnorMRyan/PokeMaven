# PokeMaven

[![Tests](https://github.com/ConnorMRyan/PokeMaven/actions/workflows/tests.yml/badge.svg)](https://github.com/ConnorMRyan/PokeMaven/actions/workflows/tests.yml)

A command-line game that recreates generation 1 Pokémon battles, for one player against the computer or two players at one keyboard. I started it in August 2020.

You can play a version of it in your browser, with sushi instead of Pokémon, at [connorryan.dev/nigirimon](https://connorryan.dev/nigirimon/).

## Play it

You need Java 14 or newer and [Maven](https://maven.apache.org/).

```
git clone https://github.com/ConnorMRyan/PokeMaven.git
cd PokeMaven
mvn package
java -jar target/PokeMaven-1.0-SNAPSHOT-jar-with-dependencies.jar
```

Run it from the `PokeMaven` folder, because that's where it looks for teams. For a quick battle, choose `2`, then enter `Red` for your team and `Blue` for the computer's.

To make your own team, choose `1`. The game downloads each Pokémon and move from [PokeAPI](https://pokeapi.co/) the first time you use it, and keeps a copy on disk.

## What's in it

- Generation 1 style damage: type matchups, same-type bonus, critical hits based on speed, and one Special stat
- Turn order by priority, then speed
- Switching, burn damage, and saving a battle to finish later
- A team builder that takes Pokémon and moves by name or ID

## Still to do

- Moves that don't do damage, such as Growl, can't be added to a team yet. Side effects, such as Flamethrower's chance to burn, are skipped.
- The computer doesn't always pick its strongest move.
- Teams don't start with any items, so "Use item" has no effect.
- One-hit knockouts, draining moves and moves that take several turns
- A battle tower mode
- Saving teams to a database

## Tests

`mvn test` runs them all. They don't need the internet.
