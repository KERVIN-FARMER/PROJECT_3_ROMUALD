package byow.Core;

import byow.TileEngine.TETile;
import com.github.javaparser.utils.ProjectRoot;
import edu.princeton.cs.algs4.StdDraw;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.Random;

import static byow.Core.Utils.*;

public class Menu {
        /** Build Menu*/
        public static final int WIDTH = 80;
        public static final int HEIGHT = 50;
        public static final int TILE_SIZE = 16;
        /** Changes start from here*/
        /** Current Working Directory. */
        static final File CWD = new File(".");

//        /** Main metadata folder. */
//        static final File proj3 = Utils.join(CWD, ".proj3");

        public Menu(char IDK) {
            StdDraw.setCanvasSize(WIDTH * 16, HEIGHT * 16);
            Font font = new Font("Monaco", Font.BOLD, 30);
            StdDraw.setFont(font);
            StdDraw.setXscale(0, WIDTH);
            StdDraw.setYscale(0, HEIGHT);
            StdDraw.clear(Color.BLACK);
            StdDraw.enableDoubleBuffering();
            switch (IDK) {
                case 'N', 'n':
                    //drawFrame("N");
                    new_Game();
                    break;
                case 'L', 'l':
                    Engine engine = new Engine();
                    engine.LoadSave();
                    break;
                case 'r', 'R':
                    Engine engine2 = new Engine();
                    engine2.RecallSave();
                    break;
                case 'Q', 'q':
                    System.exit(0);
                    break;
                default:
                    System.out.println("No Such Commands Exists");
                    System.exit(0);
            }
        }

        public void drawFrame(String s) {
            /* Take the input string S and display it at the center of the screen,
             * with the pen settings given below. */
            StdDraw.clear(Color.BLACK);
            StdDraw.setPenColor(Color.WHITE);
            Font fontBig = new Font("Monaco", Font.BOLD, 30);
            StdDraw.setFont(fontBig);
            StdDraw.text(40, 35, "Please type a seed with only numbers AND end with S or s");
            StdDraw.text(WIDTH / 2, HEIGHT / 2, s);
            StdDraw.show();
        }

        public String solicitNCharsInput() {
            String a = "";
            StdDraw.setCanvasSize(WIDTH * TILE_SIZE, HEIGHT * TILE_SIZE);
            Font font = new Font("Monaco", Font.BOLD, TILE_SIZE - 2);
            StdDraw.setFont(font);
            StdDraw.setXscale(0, WIDTH);
            StdDraw.setYscale(0, HEIGHT);
            StdDraw.clear(Color.BLACK);
            StdDraw.setPenColor(Color.WHITE);
            StdDraw.text(40, 35, "Please type a seed with only numbers and end with S or s");
            drawInputBoard("");
            while (true) {
                if (StdDraw.hasNextKeyTyped()) {
                    char temp = StdDraw.nextKeyTyped();
                    if (temp != 'S' && temp != 's') {
                        a += temp;
                        drawInputBoard( a );
                    } else {
                        break;
                    }
                }
            }
            return a;
        }
  
        public void drawInputBoard(String Input) {
            StdDraw.clear(Color.black);
            StdDraw.text(40, 35, "Please type a seed with only numbers and end with S or s");
            StdDraw.text(40, 25, Input);
            StdDraw.show();
        }

        public void new_Game() {
            String seed = solicitNCharsInput();
            Engine engine = new Engine();
            long Seed = Long.parseLong(seed);
            World world = new World(new Random(Seed));
            world.MakeWorld();
            engine.startGame(world, Seed);
            //engine.interactWithInputString('N' + seed + 's');
        }
/*
        public void load_Game() {
        }

       // This is a Problematic function
        public boolean inPut() {
            String a = "";
            while (true) {
                if (StdDraw.hasNextKeyTyped()) {
                    if (StdDraw.nextKeyTyped() == ':') {
                        a += StdDraw.nextKeyTyped();
                        if (StdDraw.nextKeyTyped() == 'Q' || StdDraw.nextKeyTyped() == 'q') {
                            a += StdDraw.nextKeyTyped();
                            return true;
                        } else {
                            break;
                        }
                    }
                }
            }
            return false;
        }
        public void quit() {
            if (inPut()) {
                setupPersistence();
                File oldFile = new File("Old.txt");
                if (!oldFile.exists()) {
                    try {
                        oldFile.createNewFile();
                        System.exit(0);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                } else {
                }
            }
        }
*/
    /** write m
     * d */
        public String readSaveFile() {
            if (Utils.join(CWD, "save.txt").exists()) {
                return readContentsAsString(Utils.join(CWD, "save.txt"));
            } else {
                return "";
            }
        }
        public void Saving(String input) {
            File oldGame = Utils.join(CWD, "save.txt");
            writeContents(oldGame, input);
        }
        public static void validateNumArgs(String cmd, String[] args, int n) {
            if (args.length != n) {
                throw new RuntimeException(
                        String.format("Invalid number of arguments for: %s.", cmd));
            }
        }
    }