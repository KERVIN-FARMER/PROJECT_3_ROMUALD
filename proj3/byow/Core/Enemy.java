package byow.Core;
import byow.TileEngine.TETile;

import java.util.ArrayList;

public class Enemy {
    TETile[][] map;
    Player player;

    private ArrayList<Entity> entityList;
    /*
    public Enemy(int entityNum) {
        EntityList = new ArrayList<>();
        for (int i = 0; i < entityNum; i++) {
            EntityList.add(new Entity());
        }
    }*/
    public ArrayList<Entity> getEntityList() {
        return entityList;
    }
    public Enemy() {
        entityList = new ArrayList<>();
    }
    public void addEntity(Pair coord) {
        entityList.add(new Entity(coord));

    }
    public class Entity {
        Pair position;
        public Entity(Pair pos) {
            position = pos;
        }
        private boolean checkStatus() {
            //check if the entity has been killed by the player. return true if alive, else remove from the enemy list
            if (!map[position.getA()][position.getB()].description().equals("enemy")) {
                destroy();
                return false;
            } else {
                return true;
            }
        }
        public void destroy() {
            entityList.remove(this);
        }
    }

}
