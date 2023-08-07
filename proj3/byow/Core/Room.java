package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

public class Room {
    private int _height;
    private int _width;
    private Pair _origin;
    private Pair _middle;

    private TETile[][] _world;
    public Room(int width, int height, int oX, int oY, TETile[][] world) {
        _height = height;
        _width = width;
        _origin = new Pair(oX, oY);
        _middle = new Pair(_origin.getA() + (_width / 2), _origin.getB() + (_height / 2));
        _world = world;
    }

    public Pair getMiddle() {
        return _middle;
    }

    public void makeRoom() {
        // here, start to paint the map with floor
        for (int x = _origin.getA(); x < _origin.getA() + _width; x++) {
            for (int y = _origin.getB(); y < _origin.getB() + _height; y++) {
                _world[x][y] = Tileset.FLOOR;
            }
        }
    }

}
