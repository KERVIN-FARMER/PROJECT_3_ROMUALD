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
    public static final int WIDTH = 80;
    public static final int HEIGHT = 50;
    public static final int TILE_SIZE = 16;
    public boolean newGame = false;
    public boolean menuCalled = false;
    public String savedInputs = "";
    public boolean lowLight = false;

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
        font = new Font("Monaco", Font.BOLD, TILE_SIZE + 4 );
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
//        Font fontBig = new Font("Monaco", Font.BOLD, 30);
//        StdDraw.setFont(fontBig);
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
//        Font fontBig = new Font("Monaco", Font.BOLD, 30);
//        StdDraw.setFont(fontBig);
        text(x / 20, y - 1, "Energy: " + world.get_player().GetEnergy());
        text(x / 20, y - 2, "Charge: " + world.get_player().GetCharge());
        text(x / 2, y - 1, world.getMap()[(int) mouseX()][(int) mouseY()].description());
//        text(x/2, 17*y/20, "Tile:");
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
            wrld.MakeWorld();
            while (i < input.length()) {
                if ((input.charAt(i) == ':' && input.charAt(i + 1) == 'q') || (input.charAt(i) == ':' && input.charAt(i + 1) == 'Q')) {
                    String saveString = "";
                    int j = 0;
                    while (input.charAt(j) != ':') {
                        saveString += input.charAt(j);
                        j++;
                    }
                    Saving(saveString);
                    return null;
                } else {
                    wrld.ProcessInput(input.charAt(i));
                }
                i++;
            }
            //then going to have to parse for other inputs
            //this bit is just for testing purposes

            /*
            TERenderer ter = new TERenderer();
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
    //this method is from an earlier version of the project, not in use noz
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
        game.PlayGame();
    }
    public String readSaveFile() {
        if (Utils.join(Menu.CWD, "save.txt").exists()) {
            return readContentsAsString(Utils.join(Menu.CWD, "save.txt"));
        } else {
            return "";
        }
    }
    public void Saving(String input) {
        File oldGame = Utils.join(Menu.CWD, "save.txt");
        writeContents(oldGame, input);
    }
    public static void validateNumArgs(String cmd, String[] args, int n) {
        if (args.length != n) {
            throw new RuntimeException(
                    String.format("Invalid number of arguments for: %s.", cmd));
        }
    }
    public void LoadSave() {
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
        wrld.MakeWorld();
        String savedInputs = "";
        while (i < input.length()) {
            wrld.ProcessInput(input.charAt(i));
            savedInputs += input.charAt(i);
            i++;
        }
        Game loaded = new Game(wrld, seed, savedInputs);
        loaded.PlayGame();
    }
    public void RecallSave() {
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
        wrld.MakeWorld();
        String savedInputs = "";
        TERenderer ter = new TERenderer();
        ter.initialize(wrld.getWidth(), wrld.getHeight());
        ter.renderFrame(wrld.getMap());
        while (i < input.length()) {
            wrld.ProcessInput(input.charAt(i));
            savedInputs += input.charAt(i);
            i++;
            ter.renderFrame(wrld.getMap());
            StdDraw.pause(500);
        }
        Game loaded = new Game(wrld, seed, savedInputs);
        loaded.PlayGame();
    }
    private void WinScreen() {
        StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        Font font = new Font("Monaco", Font.BOLD, TILE_SIZE * 3);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(40, 25, "Congratulation !");
        StdDraw.text(40, 20, "You won!");
        font = new Font("Monaco", Font.PLAIN, TILE_SIZE + 4 );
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
    private void LossScreen() {
        StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        Font font = new Font("Monaco", Font.BOLD, TILE_SIZE * 3);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(40, 25, "Welp...");
        StdDraw.text(40, 20, "Good try");
        font = new Font("Monaco", Font.PLAIN, TILE_SIZE + 4 );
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
    private void EndGame(World world) {
        if (world.AllEntitiesDead()) {
            WinScreen();
        } else {
            LossScreen();
        }
    }
    public TETile[][] LowLightMap(World world) {
        int ox = world.get_player().position.a;
        int oy = world.get_player().position.b;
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
        public World world;
        public Long Seed;

        public Game(World wrld, Long seed) {
            world = wrld;
            Seed = seed;
        }
        public Game(World wrld, Long seed, String SavedInputs) {
            world = wrld;
            Seed = seed;
            savedInputs = SavedInputs;
        }
        public void PlayGame () {
            TERenderer ter = new TERenderer();
            ter.initialize(world.getWidth(), world.getHeight());
            //world.MakeWorld();
            ter.renderFrame(world.getMap());
            Player play = world.get_player();
            boolean StopGame = false;

            while (!StopGame) {
                if (StdDraw.hasNextKeyTyped()) {
                    switch (StdDraw.nextKeyTyped()) {
                        case 'w', 'W':
                            savedInputs += 'w';
                            if (play.move('w')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                if (lowLight) {
                                    ter.renderFrame(LowLightMap(world));
                                } else {
                                    ter.renderFrame(world.getMap());
                                }
                                hud(world);
                                mouseHUD(world.getMap());
                                if (world.CheckGameOver()) {
                                    StopGame = true;
                                }
                            }
                            break;
                        case 'a', 'A':
                            savedInputs += 'a';
                            if (play.move('a')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                if (lowLight) {
                                    ter.renderFrame(LowLightMap(world));
                                } else {
                                    ter.renderFrame(world.getMap());
                                }
                                hud(world);
                                mouseHUD(world.getMap());
                                if (world.CheckGameOver()) {
                                    StopGame = true;
                                }
                            }
                            break;

                        case 's', 'S':
                            savedInputs += 's';
                            if (play.move('s')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                if (lowLight) {
                                    ter.renderFrame(LowLightMap(world));
                                } else {
                                    ter.renderFrame(world.getMap());
                                }
                                hud(world);
                                mouseHUD(world.getMap());
                                if (world.CheckGameOver()) {
                                    StopGame = true;
                                }
                            }
                            break;

                        case 'd', 'D':
                            savedInputs += 'd';
                            if (play.move('d')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                if (lowLight) {
                                    ter.renderFrame(LowLightMap(world));
                                } else {
                                    ter.renderFrame(world.getMap());
                                }
                                hud(world);
                                mouseHUD(world.getMap());
                                if (world.CheckGameOver()) {
                                    StopGame = true;
                                }
                            }
                            break;
                        case 'e', 'E':
                            savedInputs += 'e';
                            world.attack();
                            world.SetMap(play.ReturnMap());
                            world.MoveEnemies();
                            if (lowLight) {
                                ter.renderFrame(LowLightMap(world));
                            } else {
                                ter.renderFrame(world.getMap());
                            }
                            hud(world);
                            mouseHUD(world.getMap());
                            if (world.CheckGameOver()) {
                                System.out.println("ded lul");
                                StopGame = true;
                            }
                            break;
                        case ':':
                            while (!StdDraw.hasNextKeyTyped()) {
                                continue;
                            }
                            if (StdDraw.nextKeyTyped() == 'q' || StdDraw.nextKeyTyped() == 'Q') {
                                Saving("n" + Seed + "s" + savedInputs);
                                StopGame = true;
                                System.exit(0);
                            }
                            break;
                        case 't', 'T':
                            if(!lowLight) {
                                lowLight = true;
                                ter.renderFrame(LowLightMap(world));
                            } else {
                                lowLight = false;
                                ter.renderFrame(world.getMap());
                            }
                            hud(world);
                            mouseHUD(world.getMap());
                            break;
                    }
                }
            }
            while (!StdDraw.hasNextKeyTyped()) {
                continue;
            }
            EndGame(world);
        }
    }
}
