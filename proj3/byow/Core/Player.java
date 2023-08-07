package byow.Core;

import byow.TileEngine.TETile;
import byow.TileEngine.Tileset;
public class Player {
    // interaction class to be built later
    Pair position;
    private int energy;
    private int maxEnergy;
    private int charge;
    private TETile[][] map;
    private Boolean dead;

    public Player(int maxEnergy, int charge) {
        this.maxEnergy = maxEnergy;
        this.energy = maxEnergy;
        this.charge = charge;
        dead = false;
        position = new Pair(0, 0);
    }
    public Boolean move(char dir) {
        //takes in a direction to move in and  try to move. If player was able to move, update position, return true
        switch (dir) {
            case 'W', 'w':
                return checkDir(new Pair(position.getA(), position.getB() + 1));
            case 'A', 'a':
                return checkDir(new Pair(position.getA() - 1, position.getB()));
            case 'S', 's':
                return checkDir(new Pair(position.getA(), position.getB() - 1));
            case 'D', 'd':
                return checkDir(new Pair(position.getA() + 1, position.getB()));
            default:
                return false;
        }
    }
    private Boolean checkDir(Pair pos) {
        if (energy < 1) {
            return true;
        }
        if (map[pos.getA()][pos.getB()].description().equals("floor")) {
            map[pos.getA()][pos.getB()] = Tileset.AVATAR;
            map[position.getA()][position.getB()] = Tileset.FLOOR;
            position = pos;
            energy -= 1;
            return true;
        }
        if (map[pos.getA()][pos.getB()].description().equals("enemy")) {
            map[pos.getA()][pos.getB()] = Tileset.AVATAR;
            map[position.getA()][position.getB()] = Tileset.FLOOR;
            position = pos;
            energy -= 1;
            dies();
            return true;
        }
        if (map[pos.getA()][pos.getB()].description().equals("charge")) {
            map[pos.getA()][pos.getB()] = Tileset.AVATAR;
            map[position.getA()][position.getB()] = Tileset.FLOOR;
            position = pos;
            energy += 10;
            charge += 1;
            return true;
        }
        return false;
    }
    public int getCharge() {
        return charge;
    }
    public int getEnergy() {
        return energy;
    }
    public void setCharge(int num) {
        charge = num;
    }
    public void setPosition(Pair pos) {
        position = pos;
    }
    public void dies() {
        dead = true;
    }
    public boolean isDead() {
        return dead;
    }

    public void updateMap(TETile[][] map) {
        this.map = map;
    }
    public TETile[][] returnMap() {
        return map;
    }
}
