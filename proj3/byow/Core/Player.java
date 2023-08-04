package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
public class Player {
    // interaction class to be built later
    Pair position;
    private int Energy;
    private int MaxEnergy;
    private int Charge;
    private TETile[][] Map;
    private Boolean Dead;

    public Player(int maxEnergy, int charge) {
        MaxEnergy = maxEnergy;
        Energy = MaxEnergy;
        Charge = charge;
        Dead = false;
        position = new Pair (0,0);
    }
    public Boolean move(char dir) {
        //takes in a direction to move in and  try to move. If player was able to move, update position, return true
        switch (dir) {
            case 'W', 'w':
                return checkDir(new Pair(position.a, position.b + 1));
            case 'A', 'a':
                return checkDir(new Pair(position.a - 1, position.b));
            case 'S', 's':
                return checkDir(new Pair (position.a, position.b - 1));
            case 'D', 'd':
                return checkDir(new Pair(position.a + 1, position.b));
            default:
                return false;
        }
    }
    private Boolean checkDir(Pair pos) {
        if (Energy < 1) {
            return true;
        }
        if (Map[pos.a][pos.b].description().equals("floor")) {
            Map[pos.a][pos.b] = Tileset.AVATAR;
            Map[position.a][position.b] = Tileset.FLOOR;
            position = pos;
            Energy -= 1;
            return true;
        }
        if (Map[pos.a][pos.b].description().equals("enemy")) {
            Map[pos.a][pos.b] = Tileset.AVATAR;
            Map[position.a][position.b] = Tileset.FLOOR;
            position = pos;
            Energy -= 1;
            Dies();
            return true;
        }
        if (Map[pos.a][pos.b].description().equals("charge")) {
            Map[pos.a][pos.b] = Tileset.AVATAR;
            Map[position.a][position.b] = Tileset.FLOOR;
            position = pos;
            Energy += 10;
            Charge += 1;
            return true;
        }
        return false;
    }

    /* moving this to the world class
    public void attack() {
        if (true) {
            for (int i = -1; i < 2; i++) {
                for (int j = -1; j < 2; j++) {
                    if (Map[position.a + i][position.b].description().equals("enemy")) {
                        //instead of detroying the enemy object, as we don't have access to that, change the tile to floor, have the enemy check its coordinates.
                        // If it was replaced, by floor, have it destroy itself
                        Map[position.a + i][position.b] = Tileset.FLOOR;
                    }
                }
            }
            Charge -= 1;
        }
    }*/
    public int GetCharge() {
        return Charge;
    }
    public int GetEnergy() {
        return Energy;
    }
    public void SetCharge(int num) {
        Charge = num;
    }
    public void SetPosition(Pair pos) {
        position = pos;
    }
    public void Dies() {
        Dead = true;
    }
    public boolean IsDead() {
        return Dead;
    }

    public void UpdateMap(TETile[][] map) {
        Map = map;
    }
    public TETile[][] ReturnMap() {
        return Map;
    }
}
