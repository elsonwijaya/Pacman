# Pac-Man Game

## About the Game
This is an implementation of the classic **Pac-Man** game. Players navigate a maze, eat pellets, and avoid ghosts while trying to achieve the highest score.

## Features
- **Classic Gameplay** – Eat pellets and avoid ghosts.
- **Frightened Mode** – Ghosts become vulnerable for a limited time.
- **Multiple Levels** 
- **Customizable** – Modify game settings such as ghost speed and behavior.

## Download and Play
Download the file for your computer from the [latest release](https://github.com/elsonwijaya/Pacman/releases/latest). There's nothing to install, and you don't need Java.

| Computer | File ending in | How to start |
| --- | --- | --- |
| Windows 10/11 | `-windows.zip` | Right-click it, choose **Extract All**, then open `Pacman.exe` in the `Pacman` folder |
| Mac with an M-series chip | `-mac-apple-silicon.zip` | Double-click it, then open **Pacman** |
| Mac with an Intel chip | `-mac-intel.zip` | Double-click it, then open **Pacman** |
| Linux (64-bit Intel/AMD) | `-linux.tar.gz` | Extract it, then run `Pacman/bin/Pacman` |

On Windows, extract the zip before you play and keep the files in the folder together. The game can't start from inside the zip.

The game isn't signed, so your computer warns you the first time:
- **Windows**: click **More info**, then **Run anyway**.
- **Mac**: when it's blocked, go to **System Settings > Privacy & Security** and click **Open Anyway**.

## Run from Source
You need [JDK 21](https://adoptium.net/). In the project folder:
```sh
./gradlew run       # play (on Windows: .\gradlew run)
./gradlew test      # run the tests
./gradlew appImage  # build the runnable folder for the OS you're on, in build/package
```

### Release a new version
1. Change `appVersion` in `gradle.properties` and merge it.
2. Tag that commit with the same version and push the tag: `git tag v1.0.0 && git push origin v1.0.0`.

GitHub Actions then builds and tests all four downloads and publishes them as a release.

## Controls
- **Arrow Keys** – Move Pac-Man
