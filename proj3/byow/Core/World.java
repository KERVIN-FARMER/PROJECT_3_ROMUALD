package byow.Core;

import byow.TileEngine.TERenderer;
import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
import edu.princeton.cs.algs4.StdDraw;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Stack;

public class World {
    private Random _rnd;
    private int _height;
    private int _width;
    private int _level;

    private TETile[][] _map;
    private List<Room> _rooms;
    private Stack<Path> _path;
    private Player _player;
    private Enemy _enemies;
    public World(Random rnd) {
        _rnd = rnd;
        _height = 50;
        _width = 80;
        _map = new TETile[_width][_height];
        initMap();
        _rooms = new ArrayList<>();
        _path = new Stack<>();
        _player = new Player(200, 0);
        _level = 10;

    }
    public World(Random rnd, int width, int height, int level) {
        _rnd = rnd;
        _height = height;
        _width = width;
        _map = new TETile[_width][_height];
        initMap();
        _rooms = new ArrayList<>();
        _path = new Stack<>();
        _player = new Player(200, 0);
        _level = level;
    }

    public void initMap() {
        for (int i = 0; i < _width; i++) {
            for (int j = 0; j < _height; j++) {
                _map[i][j] = Tileset.NOTHING;
            }
        }
    }

    private void generateRooms() {
        // also randomly makes paths between the generated rooms
        int roomAmount = _rnd.nextInt(10, 16);
        for (int i = 0; i < roomAmount; i++) {
            int nWidth = _rnd.nextInt(4, _width / 4);
            int nHeight = _rnd.nextInt(4, _height / 4);
            int nOx = _rnd.nextInt(3, _width - nWidth - 3);
            int nOy = _rnd.nextInt(3, _height - nHeight - 3);
            //generate the room
            Room nRoom = new Room(nWidth, nHeight, nOx, nOy, _map);
            //pathMaking
            if (_rooms.size() != 0) {
                //choose a random existing room
                int roomIndex = _rnd.nextInt(_rooms.size());
                Path nPath = new Path(_rooms.get(roomIndex).getMiddle(), nRoom.getMiddle(), _map);
                _path.push(nPath);
            }
            _rooms.add(nRoom);
        }
    }
    public void makeWorld() {
        //call make room (Room.class)
        generateRooms();
        for (Room room : _rooms) {
            room.makeRoom();
        }
        //call make paths (Path.class)
        while (!_path.isEmpty()) {
            Path path = _path.pop();
            path.makePath();
        }
        //call make walls (this class)
        putWalls();
        //spawn other entities
        spawnPlayer();
        spawnCharges(_level);
        spawnEnemy(_level);
        _player.updateMap(_map);

    }
    private void putWalls() {
        //parse map and check if floors have either floor or void around them. If void, replace with wall.
        for (int x = 0; x < _width; x++) {
            for (int y = 0; y < _height; y++) {
                if (_map[x][y].description().equals("floor")) { //check if tile is floor
                    for (int i = -1; i < 2; i++) {
                        for (int j = -1; j < 2; j++) {
                            if (_map[x + i][y + j].description().equals("nothing")) {
                                _map[x + i][y + j] = Tileset.MOUNTAIN;
                            }
                        }
                    }
                }
            }
        }
    }

    private void spawnPlayer() {
        int ox = _rnd.nextInt(_width);
        int oy = _rnd.nextInt(_height);
        while (!_map[ox][oy].description().equals("floor")) {
            ox = _rnd.nextInt(_width);
            oy = _rnd.nextInt(_height);
        }
        _map[ox][oy] = Tileset.AVATAR;
        _player.setPosition(new Pair(ox, oy));
    }
    private void spawnCharges(int amount) {
        for (int i = 0; i < amount; i++) {
            int ox = _rnd.nextInt(_width);
            int oy = _rnd.nextInt(_height);
            while (!_map[ox][oy].description().equals("floor")) {
                ox = _rnd.nextInt(_width);
                oy = _rnd.nextInt(_height);
            }
            _map[ox][oy] = Tileset.CHARGE;
        }
    }

    private void spawnEnemy(int amount) {
        _enemies = new Enemy();
        for (int i = 0; i < amount; i++) {
            int ox = _rnd.nextInt(_width);
            int oy = _rnd.nextInt(_height);
            while (!_map[ox][oy].description().equals("floor")) {
                ox = _rnd.nextInt(_width);
                oy = _rnd.nextInt(_height);
            }
            _map[ox][oy] = Tileset.ENTITY;
            _enemies.addEntity(new Pair(ox, oy));
        }
    }
    public void moveEnemies() {
        if (_enemies.getEntityList().size() != 0) {
            for (Enemy.Entity ent : _enemies.getEntityList()) {
                int ox = _rnd.nextInt(-1, 2);
                int oy = _rnd.nextInt(-1, 2);
                while (!_map[ent.position.getA() + ox][ent.position.getB() + oy].description().equals("floor")
                        &&
                        !_map[ent.position.getA() + ox][ent.position.getB() + oy].description().equals("you")) {
                    ox = _rnd.nextInt(-1, 2);
                    oy = _rnd.nextInt(-1, 2);
                }
                if (_map[ent.position.getA() + ox][ent.position.getB() + oy].description().equals("you")) {
                    _map[ent.position.getA() + ox][ent.position.getB() + oy] = Tileset.ENTITY;
                    _map[ent.position.getA()][ent.position.getB()] = Tileset.FLOOR;
                    ent.position = new Pair(ent.position.getA() + ox, ent.position.getB() + oy);
                    _player.dies();
                } else {
                    _map[ent.position.getA() + ox][ent.position.getB() + oy] = Tileset.ENTITY;
                    _map[ent.position.getA()][ent.position.getB()] = Tileset.FLOOR;
                    ent.position = new Pair(ent.position.getA() + ox, ent.position.getB() + oy);
                }
            }
        }
    }
    public void attack() {
        if (_player.getCharge() > 0) {
            for (int i = -1; i < 2; i++) {
                for (int j = -1; j < 2; j++) {
                    if (_map[_player.position.getA() + i][_player.position.getB() + j].description().equals("enemy")) {
                        //instead of detroying the enemy object, as we don't have access to that,
                        // change the tile to floor, have the enemy check its coordinates.
                        // If it was replaced, by floor, have it destroy itself
                        removeEntity(new Pair(_player.position.getA() + i, _player.position.getB() + j));
                        _map[_player.position.getA() + i][_player.position.getB() + j] = Tileset.FLOOR;
                    }
                }
            }
            _player.setCharge(_player.getCharge() - 1);
        }
    }
    private void removeEntity(Pair position) {
        for (int i = 0; i < _enemies.getEntityList().size(); i++) {
            if (_enemies.getEntityList().get(i).position.equals(position)) {
                _enemies.getEntityList().get(i).destroy();
                break;
            }
        }
    }
    public Boolean checkGameOver() {
        return _player.isDead() || (_player.getCharge() < 1 && _player.getEnergy() < 1) || allEntitiesDead();
    }
    public Boolean allEntitiesDead() {
        return _enemies.getEntityList().size() == 0;
    }
    public Player getPlayer() {
        return _player;
    }

    public TETile[][] getMap() {
        return _map;
    }
    public int getHeight() {
        return _height;
    }
    public int getWidth() {
        return _width;
    }
    public void setMap(TETile[][] map) {
        _map = map;
    }
    public Random getRandom() {
        return _rnd;
    }
    public void processInput(Character c) {
        switch (c) {
            case 'w', 'W':
                if (!checkGameOver()) {
                    _player.move('w');
                    _map = _player.returnMap();
                    moveEnemies();
                }
                break;
            case 'a', 'A':
                if (!checkGameOver()) {
                    _player.move('a');
                    _map = _player.returnMap();
                    moveEnemies();
                }
                break;
            case 's', 'S':
                if (!checkGameOver()) {
                    _player.move('s');
                    _map = _player.returnMap();
                    moveEnemies();
                }
                break;
            case 'd', 'D':
                if (!checkGameOver()) {
                    _player.move('d');
                    _map = _player.returnMap();
                    moveEnemies();
                }
                break;
            case 'e', 'E':
                if (!checkGameOver()) {
                    attack();
                    moveEnemies();
                }
                break;
            default:
                break;
        }
    }
    public static void main(String[] args) {
        World wrld = new World(new Random(), 80, 50, 10);
        TERenderer ter = new TERenderer();
        ter.initialize(wrld._width, wrld._height);
        wrld.makeWorld();
        ter.renderFrame(wrld._map);
        Player play = wrld.getPlayer();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                switch (StdDraw.nextKeyTyped()) {
                    case 'z':
                        play.move('w');
                        wrld._map = play.returnMap();
                        wrld.moveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.checkGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;
                    case 'q':
                        play.move('a');
                        wrld._map = play.returnMap();
                        wrld.moveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.checkGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;

                    case 's':
                        play.move('s');
                        wrld._map = play.returnMap();
                        wrld.moveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.checkGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;

                    case 'd':
                        play.move('d');
                        wrld._map = play.returnMap();
                        wrld.moveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.checkGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;
                    case 'e':
                        wrld.attack();
                        wrld._map = play.returnMap();
                        wrld.moveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.checkGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;
                    default:
                        break;
                }
            }
        }
    }

}
