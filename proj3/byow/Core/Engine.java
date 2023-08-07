package byow.Core;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
import edu.princeton.cs.algs4.StdDraw;

import java.awt.*;
import java.io.File;
import java.util.Random;

import static byow.Core.Utils.readContentsAsString;
import static byow.Core.Utils.writeContents;
import static edu.princeton.cs.algs4.StdDraw.*;


public class Engine {
    TERenderer ter = new TERenderer();
    /* Feel free to change the width and height. */
    public int WIDTH = 80;
    public int HEIGHT = 50;
    public int TILE_SIZE = 16;
    private boolean newGame = false;
    private boolean menuCalled = false;
    private String savedInputs = "";
    private boolean lowLight = false;

    /**
     * Method used for exploring a fresh world. This method should handle all inputs,
     * including inputs from the main menu.
     */
    public void interactWithKeyboard() {
        StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        Font font = new Font("Monaco", Font.BOLD, TILE_SIZE * 3);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(40, 40, "We procrastinated :");
        StdDraw.text(40, 35, "THE GAME!!1!");
        font = new Font("Monaco", Font.BOLD, TILE_SIZE + 4);
        StdDraw.setFont(font);
        StdDraw.text(40, 30, "New Game (N)");
        StdDraw.text(40, 25, "Load Game (L)");
        StdDraw.text(40, 20, "Recall Game (R)");
        StdDraw.text(40, 10, "Quit (Q)");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                if (!menuCalled) {
                    new Menu(StdDraw.nextKeyTyped());
                    menuCalled = true;
                    break;
                }
            }
        }
    }


    /** Mouse Moving HUD */
    public void mouseHUD(TETile[][] world) {
        double x = mouseX();
        double y = mouseY();
        StdDraw.setPenColor(Color.CYAN);
        if (x < 10) {
            textRight(x, y, world[(int) x][(int) y].description());
        } else {
            textLeft(x, y, world[(int) x][(int) y].description());
        }
        StdDraw.show();
    }

    /** Title HUD */
    public void hud(World world) {
        int x = world.getWidth();
        int y = world.getHeight();
        StdDraw.setPenColor(Color.CYAN);
        text(x / 20, y - 1, "Energy: " + world.getPlayer().getEnergy());
        text(x / 20, y - 2, "Charge: " + world.getPlayer().getCharge());
        text(x / 2, y - 1, world.getMap()[(int) mouseX()][(int) mouseY()].description());
        StdDraw.show();
    }

    /**
     * Method used for autograding and testing your code. The input string will be a series
     * of characters (for example, "n123sswwdasdassadwas", "n123sss:q", "lwww". The engine should
     * behave exactly as if the user typed these characters into the engine using
     * interactWithKeyboard.
     *
     * Recall that strings ending in ":q" should cause the game to quite save. For example,
     * if we do interactWithInputString("n123sss:q"), we expect the game to run the first
     * 7 commands (n123sss) and then quit and save. If we then do
     * interactWithInputString("l"), we should be back in the exact same state.
     *
     * In other words, running both of these:
     *   - interactWithInputString("n123sss:q")
     *   - interactWithInputString("lww")
     *
     * should yield the exact same world state as:
     *   - interactWithInputString("n123sssww")
     *
     * @param input the input string to feed to your program
     * @return the 2D TETile[][] representing the state of the world
     */
    public TETile[][] interactWithInputString(String input) {
        // Fill out this method so that it run the engine using the input
        // passed in as an argument, and return a 2D tile representation of the
        // world that would have been drawn if the same inputs had been given
        // to interactWithKeyboard().
        //
        // See proj3.byow.InputDemo for a demo of how you can make a nice clean interface
        // that works for many different input types.
        if (input.charAt(0) == 'n' || input.charAt(0) == 'N') {
            // String parsedInput = parseInput(input);
            String parsedLong = "";
            int i = 1;
            while (input.charAt(i) != 'S' && input.charAt(i) != 's') {
                parsedLong += input.charAt(i);
                i++;
            }
            i++;
            long seed = Long.parseLong(parsedLong);
            World wrld = new World(new Random(seed));
            wrld.makeWorld();
            while (i < input.length()) {
                if ((input.charAt(i) == ':' && input.charAt(i + 1) == 'q') || (input.charAt(i) == ':'
                        && input.charAt(i + 1) == 'Q')) {
                    String saveString = "";
                    int j = 0;
                    while (input.charAt(j) != ':') {
                        saveString += input.charAt(j);
                        j++;
                    }
                    saving(saveString);
                    return interactWithInputString(saveString);
                } else {
                    wrld.processInput(input.charAt(i));
                }
                i++;
            }
            //then going to have to parse for other inputs
            //this bit is just for testing purposes


            /*TERenderer ter = new TERenderer();
            ter.initialize(wrld.getWidth(), wrld.getHeight());
            ter.renderFrame(wrld.getMap());*/

            return wrld.getMap();
        } else {
            if (input.charAt(0) == 'l' || input.charAt(0) == 'L') {
                String nString = "";
                for (int i = 1; i < input.length(); i++) {
                    nString += input.charAt(i);
                }
                String saved = readSaveFile();
                nString = saved + nString;
                return interactWithInputString(nString);
            }
        }
        return null;
    }
    //this method is from an earlier version of the project, not in use now
    private String parseInput(String input) {
        String res = "";
        int i = 1;
        if (input.charAt(0) == 'N' || input.charAt(0) == 'n') {
            while (input.charAt(i) != 'S' && input.charAt(i) != 's') {
                res += input.charAt(i);
                i++;
            }
        }
        return res;
    }
    /*
    public static void initialiseWorld(Random rnd) {
        World wrld = new World(rnd, WIDTH, HEIGHT);
        TERenderer ter = new TERenderer();
        ter.initialize(WIDTH, HEIGHT);
        wrld.MakeWorld();
        ter.renderFrame(wrld.getMap());
    }*/
    public void startGame(World wrld, Long seed) {
        Game game = new Game(wrld, seed);
        game.playGame();
    }
    public String readSaveFile() {
        if (Utils.join(Menu.CWD, "save.txt").exists()) {
            return readContentsAsString(Utils.join(Menu.CWD, "save.txt"));
        } else {
            return "";
        }
    }
    public void saving(String input) {
        File oldGame = Utils.join(Menu.CWD, "save.txt");
        writeContents(oldGame, input);
    }
    public static void validateNumArgs(String cmd, String[] args, int n) {
        if (args.length != n) {
            throw new RuntimeException(
                    String.format("Invalid number of arguments for: %s.", cmd));
        }
    }
    public void loadSave() {
        String input = readSaveFile();

        // String parsedInput = parseInput(input);
        String parsedLong = "";
        int i = 1;
        while (input.charAt(i) != 'S' && input.charAt(i) != 's') {
            parsedLong += input.charAt(i);
            i++;
        }
        i++;
        long seed = Long.parseLong(parsedLong);
        World wrld = new World(new Random(seed), WIDTH, HEIGHT, 9);
        wrld.makeWorld();
        String savedInputs = "";
        while (i < input.length()) {
            wrld.processInput(input.charAt(i));
            savedInputs += input.charAt(i);
            i++;
        }
        Game loaded = new Game(wrld, seed, savedInputs);
        loaded.playGame();
    }
    public void recallSave() {
        String input = readSaveFile();

        // String parsedInput = parseInput(input);
        String parsedLong = "";
        int i = 1;
        while (input.charAt(i) != 'S' && input.charAt(i) != 's') {
            parsedLong += input.charAt(i);
            i++;
        }
        i++;
        long seed = Long.parseLong(parsedLong);
        World wrld = new World(new Random(seed), WIDTH, HEIGHT, 9);
        wrld.makeWorld();
        String savedInputs = "";
        TERenderer ter = new TERenderer();
        ter.initialize(wrld.getWidth(), wrld.getHeight());
        ter.renderFrame(wrld.getMap());
        while (i < input.length()) {
            wrld.processInput(input.charAt(i));
            savedInputs += input.charAt(i);
            i++;
            ter.renderFrame(wrld.getMap());
            StdDraw.pause(500);
        }
        Game loaded = new Game(wrld, seed, savedInputs);
        loaded.playGame();
    }
    private void winScreen() {
        StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        Font font = new Font("Monaco", Font.BOLD, TILE_SIZE * 3);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(40, 25, "Congratulation !");
        StdDraw.text(40, 20, "You won!");
        font = new Font("Monaco", Font.PLAIN, TILE_SIZE + 4);
        StdDraw.setFont(font);
        StdDraw.text(40, 10, "Back to Menu (M)");
        StdDraw.text(40, 5, "Quit (Q)");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                Character input = StdDraw.nextKeyTyped();
                if (input == 'm' || input == 'M') {
                    interactWithKeyboard();
                    break;
                }
                if (input == 'q' || input == 'Q') {
                    System.exit(0);
                    break;
                }
            }
        }
    }
    private void lossScreen() {
        StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        Font font = new Font("Monaco", Font.BOLD, TILE_SIZE * 3);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(40, 25, "Welp...");
        StdDraw.text(40, 20, "Good try");
        font = new Font("Monaco", Font.PLAIN, TILE_SIZE + 4);
        StdDraw.setFont(font);
        StdDraw.text(40, 10, "Back to Menu (M)");
        StdDraw.text(40, 5, "Quit (Q)");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                Character input = StdDraw.nextKeyTyped();
                if (input == 'm' || input == 'M') {
                    interactWithKeyboard();
                    break;
                }
                if (input == 'q' || input == 'Q') {
                    System.exit(0);
                    break;
                }
            }
        }
    }
    private void endGame(World world) {
        if (world.allEntitiesDead()) {
            winScreen();
        } else {
            lossScreen();
        }
    }
    public TETile[][] lowLightMap(World world) {
        int ox = world.getPlayer().position.getA();
        int oy = world.getPlayer().position.getB();
        TETile[][] map = world.getMap();
        TETile[][] res = new TETile[world.getWidth()][world.getHeight()];

        for (int i = 0; i < world.getWidth(); i++) {
            for (int j = 0; j < world.getHeight(); j++) {
                res[i][j] = Tileset.NOTHING;
            }
        }

        for (int i = -1; i < 2; i++) {
            for (int j = -1; j < 2; j++) {
                res[ox + i][oy + j] = map[ox + i][oy + j];
            }
        }

        if (ox - 2 >= 0) {
            for (int j = -1; j < 2; j++) {
                res[ox - 2][oy + j] = map[ox - 2][oy + j];
            }
            if (ox - 3 >= 0) {
                res[ox - 3][oy] = map[ox - 3][oy];
            }
        }
        if (oy - 2 >= 0) {
            for (int i = -1; i < 2; i++) {
                res[ox + i ][oy - 2] = map[ox + i][oy - 2];
            }
            if (oy - 3 >= 0) {
                res[ox][oy - 3] = map[ox][oy - 3];
            }
        }
        if (ox + 2 <= world.getWidth()) {
            for (int j = -1; j < 2; j++) {
                res[ox + 2][oy + j] = map[ox + 2][oy + j];
            }
            if (ox + 3 <= world.getWidth()) {
                res[ox + 3][oy] = map[ox + 3][oy];
            }
        }
        if (oy + 2 <= world.getHeight()) {
            for (int i = -1; i < 2; i++) {
                res[ox + i ][oy + 2] = map[ox + i][oy + 2];
            }
            if (oy - 3 >= world.getHeight()) {
                res[ox][oy + 3] = map[ox][oy + 3];
            }
        }
        return res;
    }
    public class Game {
        //internal class which will generate and play games
        private World world;
        private Long seed;

        public Game(World wrld, Long seede) {
            world = wrld;
            seed = seede;
        }
        public Game(World wrld, Long seede, String savedInput) {
            world = wrld;
            seed = seede;
            savedInputs = savedInput;
        }
        private boolean processWorld(World world) {
            world.setMap(world.getPlayer().returnMap());
            world.moveEnemies();
            if (lowLight) {
                ter.renderFrame(lowLightMap(world));
            } else {
                ter.renderFrame(world.getMap());
            }
            hud(world);
            mouseHUD(world.getMap());
            if (world.checkGameOver()) {
                return true;
            }
            return false;
        }
        public void playGame() {
            TERenderer ter = new TERenderer();
            ter.initialize(world.getWidth(), world.getHeight());
            ter.renderFrame(world.getMap());
            Player play = world.getPlayer();
            boolean stopGame = false;

            while (!stopGame) {
                if (StdDraw.hasNextKeyTyped()) {
                    switch (StdDraw.nextKeyTyped()) {
                        case 'w', 'W':
                            savedInputs += 'w';
                            if (play.move('w')) {
                                stopGame = processWorld(world);
                            }
                            break;
                        case 'a', 'A':
                            savedInputs += 'a';
                            if (play.move('a')) {
                                stopGame = processWorld(world);
                            }
                            break;

                        case 's', 'S':
                            savedInputs += 's';
                            if (play.move('s')) {
                                stopGame = processWorld(world);
                            }
                            break;

                        case 'd', 'D':
                            savedInputs += 'd';
                            if (play.move('d')) {
                                stopGame = processWorld(world);
                            }
                            break;
                        case 'e', 'E':
                            savedInputs += 'e';
                            world.attack();
                            stopGame = processWorld(world);
                            break;
                        case ':':
                            while (!StdDraw.hasNextKeyTyped()) {
                                continue;
                            }
                            Character input = StdDraw.nextKeyTyped();
                            if (input == 'q' || input == 'Q') {
                                saving("n" + seed + "s" + savedInputs);
                                stopGame = true;
                                System.exit(0);
                            }
                            break;
                        case 't', 'T':
                            if (!lowLight) {
                                lowLight = true;
                                ter.renderFrame(lowLightMap(world));
                            } else {
                                lowLight = false;
                                ter.renderFrame(world.getMap());
                            }
                            hud(world);
                            mouseHUD(world.getMap());
                            break;
                        default:
                            break;
                    }
                }
            }
            while (!StdDraw.hasNextKeyTyped()) {
                continue;
            }
            endGame(world);
        }
    }
}
