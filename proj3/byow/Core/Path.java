package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;

public class Path {
    Pair _origin;
    Pair _destination;
    private TETile[][] _map;
    public Path(Pair origin, Pair destination, TETile[][] map) {
        _origin = origin;
        _destination = destination;
        _map = map;
    }

    public void makePath() {
        //spawn a path of floor from og to dest
        //have this be defined by edges from map, points of vertex will be center of rooms
        //start by making head
        Pair head = _origin;
        //alternatively, make random paths, not necessarily mst.
        // Need to have a head and then snake towards goal. start checking x axis then checking y axis
        while (head.getA() != _destination.getA()) {
            if (head.getA() < _destination.getA()) {
                _map[head.getA()][head.getB()] = Tileset.FLOOR;
                _map[head.getA()][head.getB() + 1] = Tileset.FLOOR;
                head = new Pair(head.getA() + 1, head.getB());
            } else {
                _map[head.getA()][head.getB()] = Tileset.FLOOR;
                _map[head.getA()][head.getB() + 1] = Tileset.FLOOR;
                head = new Pair(head.getA() - 1, head.getB());
            }
        }
        while (head.getB() != _destination.getB()) {
            if (head.getB() < _destination.getB()) {
                _map[head.getA()][head.getB()] = Tileset.FLOOR;
                _map[head.getA() + 1][head.getB()] = Tileset.FLOOR;
                head = new Pair(head.getA(), head.getB() + 1);
            } else {
                _map[head.getA()][head.getB()] = Tileset.FLOOR;
                _map[head.getA() + 1][head.getB()] = Tileset.FLOOR;
                head = new Pair(head.getA(), head.getB() - 1);
            }
        }
    }
}
