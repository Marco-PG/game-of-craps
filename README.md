# Game of Craps: Java Swing GUI

A TCSS 305 project at the University of Washington Tacoma.

## Overview

A Java Swing application for the Game of Craps. The interface includes dice and total displays, a point field, bank and betting controls, and player and house win totals.

## Technologies

- Java
- Swing: JFrame, JPanel, labels, fields, menus, and buttons
- ActionListener and event-driven programming
- Model-View-Controller (MVC) organization
- IntelliJ IDEA

## Challenge and key learnings

I separated the game rules from the Swing interface so I could test the same roll in different situations. A 7 wins on the opening roll but loses once the player has a point. A key challenge is keeping dice, point, and win-total displays consistent as a round progresses.

## Screenshot

![Game of Craps showing a winning round and player totals](game-of-craps.svg)

## Run the game

From the repository root, use JDK 19 or later on a desktop computer.

```sh
javac -d build -sourcepath src src/controller/GameOfCraps.java
java -cp build controller.GameOfCraps
```

Enter a starting bank such as 100 and select **Start**. Enter a whole-dollar bet or leave the field blank, then select **Roll Dice**. Press **F1** for the rules.

## Run the tests

In IntelliJ IDEA, mark `src` as a Sources Root and `test` as a Test Sources Root. Add JUnit 5 (Jupiter) to the test classpath and run [CrapsTest](test/model/CrapsTest.java). The 16 tests cover dice totals, point rules, payouts, input validation and session resets.

## Portfolio

[View my portfolio](https://marco-pg.github.io/#projects)
