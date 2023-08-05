package byow.Core;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import edu.princeton.cs.algs4.StdDraw;

import java.awt.*;
import java.util.Random;

import static edu.princeton.cs.algs4.StdDraw.*;

public class Engine {
    TERenderer ter = new TERenderer();
    /* Feel free to change the width and height. */
    public static final int WIDTH = 80;
    public static final int HEIGHT = 50;
    public static final int TILE_SIZE = 16;
    public boolean newGame = false;
    public boolean menuCalled = false;

    /**
     * Method used for exploring a fresh world. This method should handle all inputs,
     * including inputs from the main menu.
     */
    public void interactWithKeyboard() {
        StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
        Font font = new Font("Monaco", Font.BOLD, TILE_SIZE - 2);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(new Color(0, 0, 0));
        StdDraw.setPenColor(Color.WHITE);
        StdDraw.text(40, 40, "THE GAME");
        StdDraw.text(40, 20, "New Game: N");
        StdDraw.text(40, 15, "Load Game: L");
        StdDraw.text(40, 10, "Quit: Q");
        StdDraw.show();
        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                if (!menuCalled) {
                    new Menu(StdDraw.nextKeyTyped());
                    menuCalled = true;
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
    }

    /** Title HUD */
    public void hud(TETile[][] world) {
        int x = world.length;
        int y = world[x].length;
        text(x/10, 9*y/10, "Energy:");
        text(x/10, 8*y/10, "Charge:");
        text(x/2, 17*y/20, "Tile:");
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

        String parsedInput = parseInput(input);
        long seed = Long.parseLong(parsedInput);
        World wrld = new World(new Random(seed), WIDTH, HEIGHT, 9);
        wrld.MakeWorld();
        //this bit is just for testing purposes
        /*
        TERenderer ter = new TERenderer();
        ter.initialize(wrld.getWidth(), wrld.getHeight());
        ter.renderFrame(wrld.getMap());*/
        return wrld.getMap();
    }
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
    public void startGame(World wrld) {
        Game game = new Game(wrld);
        game.PlayGame();
    }
    public class Game {
        //internal class which will generate and play games
        public World world;

        public Game(World wrld) {
            world = wrld;
        }
        public void PlayGame () {
            TERenderer ter = new TERenderer();
            ter.initialize(world.getWidth(), world.getHeight());
            world.MakeWorld();
            ter.renderFrame(world.getMap());
            Player play = world.get_player();

            while (true) {
                if (StdDraw.hasNextKeyTyped()) {
                    switch (StdDraw.nextKeyTyped()) {
                        case 'w', 'W':
                            if (play.move('w')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                ter.renderFrame(world.getMap());
                                if (world.CheckGameOver()) {
                                    System.out.println("ded lul");
                                }
                            }
                            break;
                        case 'a', 'A':
                            if (play.move('a')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                ter.renderFrame(world.getMap());
                                if (world.CheckGameOver()) {
                                    System.out.println("ded lul");
                                }
                            }
                            break;

                        case 's', 'S':
                            if (play.move('s')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                ter.renderFrame(world.getMap());
                                if (world.CheckGameOver()) {
                                    System.out.println("ded lul");
                                }
                            }
                            break;

                        case 'd', 'D':
                            if (play.move('d')) {
                                world.SetMap(play.ReturnMap());
                                world.MoveEnemies();
                                ter.renderFrame(world.getMap());
                                if (world.CheckGameOver()) {
                                    System.out.println("ded lul");
                                }
                            }
                            break;
                        case 'e':
                            world.attack();
                            world.SetMap(play.ReturnMap());
                            world.MoveEnemies();
                            ter.renderFrame(world.getMap());
                            if (world.CheckGameOver()) {
                                System.out.println("ded lul");
                            }
                            break;
                    }
                }
            }
        }
    }
}
