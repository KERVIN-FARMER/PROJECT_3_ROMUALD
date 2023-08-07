package byow.Core;

import edu.princeton.cs.algs4.StdDraw;

import java.awt.*;
import java.io.File;

import java.util.Random;

public class Menu {

    public int WIDTH = 80;
    public int HEIGHT = 50;
    public int TILE_SIZE = 16;
    static final File CWD = new File(".");
    public Menu(char idk) {
        StdDraw.setCanvasSize(WIDTH * 16, HEIGHT * 16);
        Font font = new Font("Monaco", Font.BOLD, 30);
        StdDraw.setFont(font);
        StdDraw.setXscale(0, WIDTH);
        StdDraw.setYscale(0, HEIGHT);
        StdDraw.clear(Color.BLACK);
        StdDraw.enableDoubleBuffering();
        switch (idk) {
            case 'N', 'n':
                //drawFrame("N");
                newGame();
                break;
            case 'L', 'l':
                Engine engine = new Engine();
                engine.loadSave();
                break;
            case 'r', 'R':
                Engine engine2 = new Engine();
                engine2.recallSave();
                break;
            case 'Q', 'q':
                System.exit(0);
                break;
            default:
                System.out.println("No Such Commands Exists");
                System.exit(0);
                break;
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
                    drawInputBoard(a);
                } else {
                    break;
                }
            }
        }
        return a;
    }

    public void drawInputBoard(String input) {
        StdDraw.clear(Color.black);
        StdDraw.text(40, 35, "Please type a seed with only numbers and end with S or s");
        StdDraw.text(40, 25, input);
        StdDraw.show();
    }

    public void newGame() {
        String seed = solicitNCharsInput();
        Engine engine = new Engine();
        long seedL = Long.parseLong(seed);
        World world = new World(new Random(seedL));
        world.makeWorld();
        engine.startGame(world, seedL);
        //engine.interactWithInputString('N' + seed + 's');
    }

}