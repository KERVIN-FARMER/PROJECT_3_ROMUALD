package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
import com.github.javaparser.utils.Pair;

public class Path {
    Pair<Integer, Integer> _origin;
    Pair<Integer, Integer> _destination;
    private TETile[][] _map;
    public Path (Pair<Integer, Integer> origin, Pair<Integer, Integer> destination, TETile[][] map) {
        _origin = origin;
        _destination = destination;
        _map = map;
    }

    private void MakePath() {
        //spawn a path of floor from og to dest
        //have this be defined by edges from map, points of vertex will be center of rooms
        //start by making head
        Pair<Integer, Integer> head = _origin;
        //alternatively, make random paths, not necessarily mst. Need to have a head and then snake towards goal. start checking x axis then checking y axis
        while (head.a != _destination.a) {
            if (head.a < _destination.a) {
                _map[head.a][head.b] = Tileset.FLOOR;
                _map[head.a][head.b + 1] = Tileset.FLOOR;
                head = new Pair<>(head.a + 1, head.b );
            } else {
                _map[head.a][head.b] = Tileset.FLOOR;
                _map[head.a][head.b + 1] = Tileset.FLOOR;
                head = new Pair<>(head.a - 1, head.b );
            }
        }
        while (head.b != _destination.b) {
            if (head.b < _destination.b) {
                _map[head.a][head.b] = Tileset.FLOOR;
                _map[head.a + 1][head.b] = Tileset.FLOOR;
                head = new Pair<>(head.a , head.b + 1);
            } else {
                _map[head.a][head.b] = Tileset.FLOOR;
                _map[head.a + 1][head.b] = Tileset.FLOOR;
                head = new Pair<>(head.a, head.b - 1);
            }
        }
    }
}
