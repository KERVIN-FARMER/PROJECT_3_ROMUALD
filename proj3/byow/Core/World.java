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
    public World (Random rnd) {
        _rnd = rnd; // not making an empty constructor bc need to be able to track seed (System.currentTimeMillis() will be used to make random seeds)
        _height = 50;
        _width = 80;
        _map = new TETile[_width][_height];
        InitMap();
        _rooms = new ArrayList<>();
        _path = new Stack<>();
        _player = new Player(200, 0);
        _level = 10;

    }
    public World (Random rnd, int width, int height, int level) {
        _rnd = rnd;
        _height = height;
        _width = width;
        _map = new TETile[_width][_height];
        InitMap();
        _rooms = new ArrayList<>();
        _path = new Stack<>();
        _player = new Player(200, 0);
        _level = level;
    }

    public void InitMap () {
        for (int i = 0; i < _width; i++) {
            for (int j = 0; j < _height; j++) {
                _map[i][j] = Tileset.NOTHING;
            }
        }
    }

    private void GenerateRooms() {
        // also randomly makes paths between the generated rooms
        int RoomAmount = _rnd.nextInt(10,16);
        for (int i = 0; i < RoomAmount; i++) {
            int nWidth = _rnd.nextInt(4,_width/4);
            int nHeight = _rnd.nextInt(4,_height/4);
            int nOx = _rnd.nextInt(3,_width - nWidth - 3);
            int nOy = _rnd.nextInt(3,_height - nHeight - 3);
            //generate the room
            Room nRoom = new Room( nWidth, nHeight, nOx, nOy, _map);
            //pathMaking
            if(_rooms.size() != 0) {
                //choose a random existing room
                int roomIndex = _rnd.nextInt(_rooms.size());
                Path nPath = new Path(_rooms.get(roomIndex).getMiddle(), nRoom.getMiddle(), _map);
                _path.push(nPath);
            }
            _rooms.add(nRoom);
        }
    }
    public void MakeWorld() {
        //call make room (Room.class)
        GenerateRooms();
        for (Room room : _rooms) {
            room.MakeRoom();
        }
        //call make paths (Path.class)
        while (!_path.isEmpty()) {
            Path path = _path.pop();
            path.MakePath();;
        }
        //call make walls (this class)
        putWalls();
        //spawn other entities
        SpawnPlayer();
        SpawnCharges(_level);
        SpawnEnemy(_level);
        _player.UpdateMap(_map);

    }
    private void putWalls() {
        //parse map and check if floors have either floor or void around them. If void, replace with wall.
        for(int x = 0; x < _width; x++) {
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

    private void SpawnPlayer() {
        int ox = _rnd.nextInt(_width);
        int oy = _rnd.nextInt(_height);
        while(!_map[ox][oy].description().equals("floor")) {
            ox = _rnd.nextInt(_width);
            oy = _rnd.nextInt(_height);
        }
        _map[ox][oy] = Tileset.AVATAR;
        _player.SetPosition(new Pair(ox, oy));
    }
    private void SpawnCharges(int amount) {
        for (int i = 0; i < amount; i++) {
            int ox = _rnd.nextInt(_width);
            int oy = _rnd.nextInt(_height);
            while(!_map[ox][oy].description().equals("floor")) {
                ox = _rnd.nextInt(_width);
                oy = _rnd.nextInt(_height);
            }
            _map[ox][oy] = Tileset.CHARGE;
        }
    }

    private void SpawnEnemy(int amount) {
        _enemies = new Enemy();
        for (int i = 0; i < amount; i++) {
            int ox = _rnd.nextInt(_width);
            int oy = _rnd.nextInt(_height);
            while(!_map[ox][oy].description().equals("floor")) {
                ox = _rnd.nextInt(_width);
                oy = _rnd.nextInt(_height);
            }
            _map[ox][oy] = Tileset.ENTITY;
            _enemies.AddEntity(new Pair(ox, oy));
        }
    }
    public void MoveEnemies() {
        if(_enemies.EntityList.size() != 0) {
            for (Enemy.Entity ent : _enemies.EntityList) {
                int ox = _rnd.nextInt(-1, 2);
                int oy = _rnd.nextInt(-1, 2);
                while (!_map[ent.position.a + ox][ent.position.b + oy].description().equals("floor") && !_map[ent.position.a + ox][ent.position.b + oy].description().equals("you")) {
                    ox = _rnd.nextInt(-1, 2);
                    oy = _rnd.nextInt(-1, 2);
                }
                if (_map[ent.position.a + ox][ent.position.b + oy].description().equals("you")) {
                    _map[ent.position.a + ox][ent.position.b + oy] = Tileset.ENTITY;
                    _map[ent.position.a][ent.position.b] = Tileset.FLOOR;
                    ent.position = new Pair(ent.position.a + ox, ent.position.b + oy);
                    _player.Dies();
                } else {
                    _map[ent.position.a + ox][ent.position.b + oy] = Tileset.ENTITY;
                    _map[ent.position.a][ent.position.b] = Tileset.FLOOR;
                    ent.position = new Pair(ent.position.a + ox, ent.position.b + oy);
                }
            }
        }
    }
    public void attack() {
        if (_player.GetCharge() > 0) {
            for (int i = -1; i < 2; i++) {
                for (int j = -1; j < 2; j++) {
                    if (_map[_player.position.a + i][_player.position.b + j].description().equals("enemy")) {
                        //instead of detroying the enemy object, as we don't have access to that, change the tile to floor, have the enemy check its coordinates.
                        // If it was replaced, by floor, have it destroy itself
                        RemoveEntity(new Pair(_player.position.a + i, _player.position.b + j));
                        _map[_player.position.a + i][_player.position.b + j] = Tileset.FLOOR;
                    }
                }
            }
            _player.SetCharge(_player.GetCharge() - 1);
        }
    }
    private void RemoveEntity(Pair position) {
        for (int i = 0; i < _enemies.EntityList.size(); i++) {
            if ( _enemies.EntityList.get(i).position.equals(position)) {
                _enemies.EntityList.get(i).Destroy();
                break;
            }
        }
    }
    public Boolean CheckGameOver() {
        return _player.IsDead() || (_player.GetCharge() < 1 && _player.GetEnergy() < 1) || AllEntitiesDead();
    }
    public Boolean AllEntitiesDead() {
         return _enemies.EntityList.size() == 0;
    }
    public Player get_player() {
        return _player;
    }

    public TETile[][] getMap(){
        return _map;
    }
    public int getHeight() {
        return _height;
    }
    public int getWidth() {
        return _width;
    }
    public void SetMap(TETile[][] map) {
        _map = map;
    }
    public Random getRandom() {
        return _rnd;
    }
    public void ProcessInput(Character c) {
        switch (c) {
            case 'w', 'W':
                if (!CheckGameOver()) {
                    _player.move('w');
                    _map = _player.ReturnMap();
                    MoveEnemies();
                }
                break;
            case 'a', 'A':
                if (!CheckGameOver()) {
                    _player.move('a');
                    _map = _player.ReturnMap();
                    MoveEnemies();
                }
                break;
            case 's', 'S':
                if (!CheckGameOver()) {
                    _player.move('s');
                    _map = _player.ReturnMap();
                    MoveEnemies();
                }
                break;
            case 'd', 'D':
                if (!CheckGameOver()) {
                    _player.move('d');
                    _map = _player.ReturnMap();
                    MoveEnemies();
                }
                break;
            case 'e', 'E':
                if (!CheckGameOver()) {
                    attack();
                    MoveEnemies();
                }
                break;
        }
    }
    public static void main(String[] args) {
        World wrld = new World(new Random(), 80, 50, 10);
        TERenderer ter = new TERenderer();
        ter.initialize(wrld._width, wrld._height);
        wrld.MakeWorld();
        ter.renderFrame(wrld._map);
        Player play = wrld.get_player();

        while (true) {
            if (StdDraw.hasNextKeyTyped()) {
                switch (StdDraw.nextKeyTyped()) {
                    case 'z':
                        play.move('w');
                        wrld._map = play.ReturnMap();
                        wrld.MoveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.CheckGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;
                    case 'q':
                        play.move('a');
                        wrld._map = play.ReturnMap();
                        wrld.MoveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.CheckGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;

                    case 's':
                        play.move('s');
                        wrld._map = play.ReturnMap();
                        wrld.MoveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.CheckGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;

                    case 'd':
                        play.move('d');
                        wrld._map = play.ReturnMap();
                        wrld.MoveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.CheckGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;
                    case 'e':
                        wrld.attack();
                        wrld._map = play.ReturnMap();
                        wrld.MoveEnemies();
                        ter.renderFrame(wrld._map);
                        if (wrld.CheckGameOver()) {
                            System.out.println("ded lul");
                        }
                        break;
                }
            }
        }
    }

}
