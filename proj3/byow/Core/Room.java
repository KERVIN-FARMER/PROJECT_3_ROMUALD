package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
import com.github.javaparser.utils.Pair;

public class Room {
    private int _height;
    private int _width;
    private Pair<Integer, Integer> _origin;
    private Pair<Integer, Integer> _middle;

    private TETile[][] _world;
    public Room(int width, int height, int oX, int oY, TETile[][] world) {
        _height = height;
        _width = width;
        _origin = new Pair<>(oX, oY);
        _middle = new Pair<>(_origin.a + (_width / 2), _origin.b + (_height / 2));
        _world = world;
    }

    public Pair<Integer, Integer> getMiddle() {
        return _middle;
    }

    public void MakeRoom() {
        // here, start to paint the map with floor
        for (int x = _origin.a; x < _origin.a + _width; x++) {
            for (int y = _origin.b; y < _origin.b + _height; y++) {
                _world[x][y] = Tileset.FLOOR;
            }
        }
    }

}
