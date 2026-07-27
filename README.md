# BookRegistry 1.0.0

Stores signed Written Books in a YAML file and reproduces them for online players. Titles, authors, and every page are saved as strings and persist across server restarts.

## Requirements

- Java 21
- Spigot 1.21.1 or Paper 1.21.1

## Commands

- `/bookregister <name>` — Registers the signed book in the executor's main hand. Operator player only.
- `/bookgive <player|@p> <name>` — Gives a registered book to an online player. Supports console and command blocks.
- `/booklist` — Lists registered book keys.
- `/bookremove <name>` — Removes a registered book.

Book data is stored in `plugins/BookRegistry/books.yml`.

## Installation

1. Copy the JAR file into the server's `plugins` directory.
2. Start or fully restart the server.
3. Review the generated configuration files before production use.

## Building from Source

```bash
mvn clean package
```

The Maven project uses the Spigot 1.21.1 API with `provided` scope.

## Maintainer

`dev`
