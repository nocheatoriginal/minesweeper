# Minesweeper

![minesweeper](app/src/main/resources/preview.png)

### Controls

| Input | Action |
| --- | --- |
| Left click | Open a cell, or open the neighbours of a number once all its mines are flagged |
| Right click, Ctrl + click, `F` or `Space` | Place or remove a flag |
| `M` or the flag button | Flag mode: left click places flags |
| `N`, `F2` or the face button | New game |

Changed your mind? Drag off the cell before releasing the left button.

### Build and Run

#### Use the gradle wrapper to make sure the application works properly!

```sh
# building the application ...
./gradlew clean build
./gradlew run
```

### Run the application in debug mode

```sh
./gradlew debug
```

The debug window shows the solution and follows your moves. Closed it? Bring it back with
**Debug → Show Debug Window** in the menu bar (`Cmd + D` / `Ctrl + D`).

### Regenerating the preview image

```sh
# plays a short scripted game and writes app/src/main/resources/preview.png (2x scale)
./gradlew preview
```

### Generating and executing Jar-File

```sh
./gradlew clean build shadowJar
java --module-path $PATH_TO_FX --add-modules javafx.controls -jar app/build/libs/minesweeper.jar
# for debug mode, add the following argument at the end: "DEBUG"
```

#### Author: 
[nocheatoriginal](https://github.com/nocheatoriginal)