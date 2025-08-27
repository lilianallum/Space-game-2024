package sample;

import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.FileInputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Random;



/*
TO DO:
    - Put more star set up into its class or into stationary object
    - Noughts and crosses into classes??
 */

public class Main extends Application {

    // global variables - try to get rid of
    boolean goUp, goDown, goRight, goLeft;

    //instances of classes:
    AstronautClass astronautObj;
    ImageView starView;
    StationaryObject cometObj;
    StationaryObject purplePlanetObj;

    Image star;
    InputStream stream1;

    int height;
    int width;

    //Scenes:
    Scene gameScene;
    Scene titleScene;
    Scene winScene;
    Scene noughtsScene;
    Scene crossesScene;

    // Labels that must be able to change
    Label scoreBoard;
    Label XOWhoWon;
    int score;


    // Stars- put into class??
    int newStar; // must be global as does not like redefining
    String starType;
    ArrayList<Star> stars;
    double minStarXRange; // <- can add this to star class or stationary object??
    double maxStarXRange;
    double minStarYRange;
    double maxStarYRange;

    Stage stage;

    // noughts and crosses:
    char[][] grid;
    int[][] numberGrid;
    Button[][] squares;
    Label[][] robotSquares;
    static char nought = 'O';
    static char cross = 'X';
    static char blank = ' ';
    int turns;

    // run the stage
    @Override
    public void start(Stage primaryStage) {
        // sets up the stage - calls functions to set up scenes
        try {
            height = 600;
            width = 600;
            stage = primaryStage;
            setUpTitleScene();
            setUpGameScene();
            setUpWinScene();
            setUpCrossesScene();
            setUpNoughtsScene();
            primaryStage.setTitle("Space Game");
            InputStream stream3 = new FileInputStream("astronaut_icon.PNG");
            primaryStage.getIcons().add(new Image(stream3));
            primaryStage.setScene(titleScene); // adds scene to stage
            primaryStage.show();
        } catch (Exception FileNotFound) {
            System.out.println("Icon file not found or cannot add elements to a scene.");
        }
    }

    // **TITLE SCENE**
    private void setUpTitleScene() {
        // displays text with instructions, also has the start button to switch to game scene
        VBox loadGame = new VBox(10);
        Label instructions = new Label();
        instructions.setText("Use ASWD to move the astronaut.");
        instructions.setStyle("-fx-font: 24 Calibri; -fx-text-fill: black;");
        Label instructions2 = new Label();
        instructions2.setText("Collect the stars and avoid the asteroid.");
        instructions2.setStyle("-fx-font: 24 Calibri; -fx-text-fill: black;");
        Label instructions3 = new Label();
        instructions3.setText("Stars are worth 1 point, asteroid is minus 10.");
        instructions3.setStyle("-fx-font: 24 Calibri; -fx-text-fill: black;");
        Label instructions4 = new Label();
        instructions4.setText("Reach 10 points to win");
        instructions4.setStyle("-fx-font: 24 Calibri; -fx-text-fill: black;");
        Button start = new Button();
        start.setText("Start");
        start.setStyle("-fx-background-color: black; -fx-font: 24 Calibri; -fx-text-fill: white;");
        start.setPrefSize(100, 40);
        start.setOnAction(e -> start_Click());
        loadGame.getChildren().addAll(instructions, instructions2, instructions3, instructions4, start);
        loadGame.setStyle("-fx-background-color: powderBlue;");
        titleScene = new Scene(loadGame, width, height);
    }

    private void start_Click() {
        // start button switches to game scene
        score = 0;
        stage.setScene(gameScene);
        randomStar();
    }

    // **MAIN SCENE**


    private void setUpGameScene() {
        // adds reset button, scoreboard and sprites to the scene
        // has the code that the astronaut uses to see which keys are pressed
        // creates a scoreboard and reset button - calls functions to set up sprites
        Button resetButton = new Button();
        resetButton.setStyle("-fx-background-color: slateblue; -fx-font: 20 Calibri; -fx-text-fill: white;");
        resetButton.setText("Reset");
        resetButton.setPrefSize(100, 40);
        resetButton.setOnAction(e -> resetButton_Click());
        scoreBoard = new Label();
        score = 0;
        scoreBoard.setStyle("-fx-font: 32 Calibri; -fx-text-fill: white;");
        scoreBoard.setText("     Score: " + score);
        setUpAstronaut();
        setUpStar();
        setUpComet();
        setUpPurplePlanet();
        Group root = new Group();
        BorderPane pane = new BorderPane();
        pane.setPrefSize(500, 600);
        pane.setRight(resetButton);
        pane.setLeft(scoreBoard);
        root.getChildren().addAll(astronautObj.astronautView, starView, cometObj.imageView, purplePlanetObj.imageView, pane); //adds to group (root) pane
        gameScene = new Scene(root, width, height); // adds root to scene
        gameScene.setFill(Color.BLACK);
        gameScene.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                switch (event.getCode()) {
                    case W:
                        goUp = true;
                        break;
                    case S:
                        goDown = true;
                        break;
                    case A:
                        goLeft = true;
                        break;
                    case D:
                        goRight = true;
                        break;
                }

            }
        });

        gameScene.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent event) {
                switch (event.getCode()) {
                    case W:
                        goUp = false;
                        break;
                    case S:
                        goDown = false;
                        break;
                    case A:
                        goLeft = false;
                        break;
                    case D:
                        goRight = false;
                        break;
                }
            }
        });

        AnimationTimer aniTime = new AnimationTimer() {
            @Override
            public void handle(long now) {
                int dx = 0, dy = 0;

                if (goUp) dy -= 2;
                if (goDown) dy += 2;
                if (goRight) dx += 2;
                if (goLeft) dx -= 2;

                astronautObj.moveAstronautBy(dx, dy);
                detectStarCollision();
                detectAsteroidCollision();
                detectPurplePlanetCollision();
            }
        };
        aniTime.start();
    }

    private void resetButton_Click() {
        // resets game
        randomStar();
        cometObj.setXpos(90);
        cometObj.setYpos(400);
        cometObj.setStationaryObjectCoordinates();
        astronautObj.moveAstronautTo(width / 2, height / 2);
        score = 0;
        scoreBoard.setText("     Score: " + score);
    }


    private void setUpPurplePlanet() {
        try {
            purplePlanetObj = new StationaryObject("purplePlanet.PNG", 400, 120);
            purplePlanetObj.setXpos(400);
            purplePlanetObj.setYpos(120);
            purplePlanetObj.setStationaryObjectCoordinates();
        } catch (Exception FileNotFound) {
            System.out.println("Purple planet file not found");
        }
    }

    private void detectPurplePlanetCollision() {
        // switches to mini game
        if (astronautObj.Xpos > purplePlanetObj.minObjectXRange && astronautObj.Xpos < purplePlanetObj.maxObjectXRange) {
            if (astronautObj.Ypos > purplePlanetObj.minObjectYRange && astronautObj.Ypos < purplePlanetObj.maxObjectYRange) {
                startXOGame();
                turns = 0;
                goUp = false;
                goDown = false;
                goLeft = false;
                goRight = false;
                astronautObj.moveAstronautTo(width / 2, height / 2);
            }
        }
    }

    // **ASTRONAUT**

    private void setUpAstronaut() {
        // creates main player sprite
        try {
            astronautObj = new AstronautClass("astronaut.PNG", 300, 300);
            astronautObj.moveAstronautTo(width / 2, height / 2);
        } catch (Exception FileNotFound) {
            System.out.println("Astronaut file not found");
        }
    }


    // **STARS**

    private void setUpStar() {
        // uses a dynamic array and Star class to store information about different star kinds
        stars = new ArrayList<Star>();
        stars.add(new Star(35, "yellow", 2));
        stars.add(new Star(75, "red", 5));
        stars.add(new Star(50, "blue", 3));
        stars.add(new Star(30, "green", 1));
        starView = new ImageView();
        randomStar();
    }

    private void randomStar() {
        // picks a random star from dynamic array and makes that sprite
        Random rand = new Random();
        try {
            newStar = rand.nextInt(4);
            starType = stars.get(newStar).getColour();
            stream1 = new FileInputStream(starType + "Star.PNG");
            star = new Image(stream1);
            starView.setImage(star);
            starView.setFitHeight(stars.get(newStar).getSize());
            starView.setFitWidth(stars.get(newStar).getSize());
            setStarRandomCoordinates();
        } catch (Exception FileNotFound) {
            System.out.println("Star file not found");
        }
    }

    private void setStarRandomCoordinates() {
        // moves star to random position but not underneath asteroid
        Random rand = new Random();
        boolean validStarPlacement = false;
        int starX = 0;
        int starY = 0;
        while (!validStarPlacement) {
            starX = rand.nextInt(width - 30);
            starY = rand.nextInt(height - 30);
            if (starX < cometObj.maxObjectXRange && starX > cometObj.minObjectXRange
                    && starY < cometObj.maxObjectXRange && starY > cometObj.minObjectYRange) { // comet coordinates
                validStarPlacement = false;
            } else if (starX < purplePlanetObj.maxObjectXRange + 20 && starX > purplePlanetObj.minObjectXRange
                    && starY < purplePlanetObj.maxObjectYRange + 20 && starY > purplePlanetObj.minObjectYRange) {
                validStarPlacement = false;
            } else {
                validStarPlacement = true;
            }
        }
        starView.setX(starX);
        starView.setY(starY);
        //System.out.println(starX + "," + starY);
        minStarXRange = starX - 100;
        minStarYRange = starY - 60;
        maxStarXRange = starX + 30;
        maxStarYRange = starY + 30;
    }

    private void detectStarCollision() {
        // scores points for collecting stars and then chooses new star
        // checks if game is won
        if (astronautObj.Xpos > minStarXRange && astronautObj.Xpos < maxStarXRange) {
            // in line with star X
            if (astronautObj.Ypos > minStarYRange && astronautObj.Ypos < maxStarYRange) {
                // in line with star Y
                score = score + stars.get(newStar).getPoints();
                //System.out.println("Collision");
                randomStar(); // moves the star
            }
        }
        scoreBoard.setText("  Score: " + score);
        if (score >= 100) {
            scoreBoard.setText("You win!");
            score = 0;
            stage.setScene(winScene); // does not switch scene if win is from noughts and crosses
            goUp = false;
            goDown = false;
            goLeft = false;
            goRight = false;
        }
    }

    // **ASTEROID**

    private void setUpComet() {
        try {
            cometObj = new StationaryObject("comet.PNG", 90, 400);
            cometObj.setXpos(90);
            cometObj.setYpos(400);
            cometObj.setStationaryObjectCoordinates();
        } catch (Exception FileNotFound) {
            System.out.println("Asteroid file not found");
        }

    }

    private void detectAsteroidCollision() {
        // removes 10 points for colliding with obstacle
        if (astronautObj.Xpos > cometObj.minObjectXRange && astronautObj.Xpos < cometObj.maxObjectXRange) {
            if (astronautObj.Ypos > cometObj.minObjectYRange && astronautObj.Ypos < cometObj.maxObjectYRange) {
                score = score - 10;
                cometObj.setXpos(-100);
                cometObj.setYpos(-100);
                cometObj.setStationaryObjectCoordinates();
            }
        }
        scoreBoard.setText("  Score: " + score);
    }


    //** NOUGHTS AND CROSSES**
    private void setUpCrossesScene() {
        /* User interface for noughts and crosses made up of 3x3 buttons using a grid pane
        Allows user to click a button to select their move
         */
        Label text = new Label();
        text.setText("Noughts and crosses    ");
        text.setStyle("-fx-font: 24 Calibri; -fx-text-fill: white;");
        Label text2 = new Label("Player turn's.      Player is X");
        text2.setStyle("-fx-font: 24 Calibri; -fx-text-fill: white;");
        GridPane buttonGrid = new GridPane();
        buttonGrid.setVgap(20);
        //buttonGrid.setHgap(20);
        squares = new Button[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                squares[j][i] = new Button(String.valueOf(blank));
                squares[j][i].setStyle("-fx-background-color: white; -fx-font:" +
                        " 24 Calibri; -fx-text-fill: black;");
                squares[j][i].setPrefSize(80, 80);
            }
        }
        squares[0][0].setOnAction(e -> square_Click(0, 0));
        squares[0][1].setOnAction(e -> square_Click(0, 1));
        squares[0][2].setOnAction(e -> square_Click(0, 2));
        squares[1][0].setOnAction(e -> square_Click(1, 0));
        squares[1][1].setOnAction(e -> square_Click(1, 1));
        squares[1][2].setOnAction(e -> square_Click(1, 2));
        squares[2][0].setOnAction(e -> square_Click(2, 0));
        squares[2][1].setOnAction(e -> square_Click(2, 1));
        squares[2][2].setOnAction(e -> square_Click(2, 2));
        buttonGrid.addRow(0, text, text2);
        buttonGrid.addRow(1, squares[0][0], squares[1][0], squares[2][0]);
        buttonGrid.addRow(2, squares[0][1], squares[1][1], squares[2][1]);
        buttonGrid.addRow(3, squares[0][2], squares[1][2], squares[2][2]);
        buttonGrid.setStyle("-fx-background-color: black;");
        crossesScene = new Scene(buttonGrid, width, height);
    }

    private void setUpNoughtsScene() {
        /*
        This scene is used to split up the robot and user's turns as it briefly appears when robot chooses their move.
        It is also shown at the end of the match to tell you who has one or lost.
        Will return to main game scene when user clicks button*/
        Label text = new Label("Computer turn. Player is X");
        text.setStyle("-fx-font: 24 Calibri; -fx-text-fill: white;");
        Label text3 = new Label("Noughts and crosses       ");
        text3.setStyle("-fx-font: 24 Calibri; -fx-text-fill: white;");
        XOWhoWon = new Label();
        XOWhoWon.setStyle("-fx-font: 24 Calibri; -fx-text-fill: white;");
        Button backToGame = new Button("Back");
        backToGame.setStyle("-fx-background-color: white; -fx-font: 24 Calibri; -fx-text-fill: black;");
        backToGame.setPrefSize(100, 40);
        backToGame.setOnAction(e -> back_Click());
        GridPane labelGrid = new GridPane();
        labelGrid.setVgap(20);
        robotSquares = new Label[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                robotSquares[j][i] = new Label(String.valueOf(blank));
                robotSquares[j][i].setStyle("-fx-font: 24 Calibri; -fx-text-fill: white;");
                robotSquares[j][i].setPrefSize(80, 80);
            }
        }
        labelGrid.addRow(0, text3, text);
        labelGrid.addRow(1, robotSquares[0][0], robotSquares[1][0], robotSquares[2][0]);
        labelGrid.addRow(2, robotSquares[0][1], robotSquares[1][1], robotSquares[2][1]);
        labelGrid.addRow(3, robotSquares[0][2], robotSquares[1][2], robotSquares[2][2]);
        labelGrid.addRow(4, XOWhoWon, backToGame);
        labelGrid.setStyle("-fx-background-color: black;");
        noughtsScene = new Scene(labelGrid, width, height);
    }


    private void back_Click() {
        // start button switches to game scene
        astronautObj.Xpos = width / 2;
        astronautObj.Ypos = height / 2;
        astronautObj.moveAstronautTo(width / 2, height / 2);
        stage.setScene(gameScene);
    }

    public void updateButtons(char[][] grid) {
        // makes both versions of game display the correct nought or cross
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                squares[j][i].setText(String.valueOf(grid[j][i]));
                robotSquares[j][i].setText(String.valueOf(grid[j][i]));
            }
        }
    }

    public void startXOGame() {
        // sets up the game and passes turn to the player
        grid = setUpSquares();
        updateButtons(grid);
        numberGrid = new int[3][3];
        stage.setScene(crossesScene);
    }

    public char[][] setUpSquares() {
        // sets up a 3x3 grid to store the game
        char[][] setUpGrid = new char[3][3];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                setUpGrid[j][i] = blank;
            }
        }
        return setUpGrid;
    }


    private void square_Click(int j, int i) {
        // updates the square the player chooses and passes turn back to robot
        if (grid[j][i] == blank) {
            squares[j][i].setText(String.valueOf(cross));
            grid[j][i] = cross;
            numberGrid[j][i] = 1;
            updateButtons(grid);
            stage.setScene(noughtsScene);
            turns++;
            if (turns != 9) {
                robotMakeMove(grid);
            } else {
                if (!checkGameWon()) {
                    checkDraw();
                }
            }
        }
    }

    public void robotMakeMove(char[][] grid) {
        // random square chosen and robot move placed there.
        boolean validMove = false;
        Random RandomInt = new Random();
        while (!validMove) {
            int row = RandomInt.nextInt(3);
            int column = RandomInt.nextInt(3);
            if (grid[column][row] == blank) {
                validMove = true;
                grid[column][row] = nought;
                numberGrid[column][row] = -1; // makes too many moves
                turns++;
                updateButtons(grid);
                stage.setScene(crossesScene);
            }
        }
        checkGameWon();
    }

    public void checkDraw() {
        // checks if all squares are filled and if there is no win
        if (turns == 9) {
            XOWhoWon.setText("The game is a draw. 0 points");
            stage.setScene(noughtsScene);
        }
    }


    public boolean checkGameWon() {
        /*
        To check who wins, this procedure makes use of a second 3x3 grid where Os are -1 and Xs are 1
        This means if 3 are in a row it will equal -3 for a robot and 3 for the player
        This adds up each row, column and diagonal and if a total of 3 or -3 is found the program will end
        and a message saying who one is displayed
         */
        boolean gameWon = false;
        int leftColumn = 0;
        int middleColumn = 0;
        int rightColumn = 0;
        int topRow = 0;
        int middleRow = 0;
        int bottomRow = 0;
        int positiveDiagonal = 0;
        int negativeDiagonal = 0;
        int j = 2;
        for (int i = 0; i < 3; i++) {
            leftColumn = leftColumn + numberGrid[0][i];
            middleColumn = middleColumn + numberGrid[1][i];
            rightColumn = rightColumn + numberGrid[2][i];
            topRow = topRow + numberGrid[i][0];
            middleRow = middleRow + numberGrid[i][1];
            bottomRow = bottomRow + numberGrid[i][2];
            positiveDiagonal = positiveDiagonal + numberGrid[i][i];
            negativeDiagonal = negativeDiagonal + numberGrid[i][j];
            j--;
        }
        if (leftColumn == 3 || middleColumn == 3 || rightColumn == 3 || topRow == 3 || middleRow == 3
                || bottomRow == 3 || positiveDiagonal == 3 || negativeDiagonal == 3) {
            gameWon = true;
            XOWhoWon.setText("You won!     + 25 points");
            score = score + 25;
            if (score >= 100) {
                stage.setScene(winScene);
                score = 0;
            } else {
                stage.setScene(noughtsScene);
            } // when back to main scene character gets stuck in top right corner
        } else if (leftColumn == -3 || middleColumn == -3 || rightColumn == -3 || topRow == -3 || middleRow == -3
                || bottomRow == -3 || positiveDiagonal == -3 || negativeDiagonal == -3) {
            gameWon = true;
            XOWhoWon.setText("You lost :(      - 10 points");
            score = score - 10;
            stage.setScene(noughtsScene);
        }
        return gameWon;
    }


    // ** WIN SCENE**
    private void setUpWinScene() {
        // final scene for if the player wins the game
        VBox winGame = new VBox(10);
        Label winningText = new Label();
        winningText.setText("Well Done. You got 100 points and won!");
        winningText.setStyle("-fx-font: 24 Calibri; -fx-text-fill: black;");
        Button playAgain = new Button();
        playAgain.setText("Play Again");
        playAgain.setStyle("-fx-background-color: black; -fx-font: 24 Calibri; -fx-text-fill: white;");
        playAgain.setPrefSize(200, 40);
        playAgain.setOnAction(e -> start_Click());
        winGame.getChildren().addAll(winningText, playAgain);
        winGame.setStyle("-fx-background-color: powderBlue;");
        winScene = new Scene(winGame, width, height);
    }
}
