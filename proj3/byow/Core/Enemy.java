package byow.Core;
import byow.TileEngine.TETile;

import java.util.ArrayList;

public class Enemy {
    TETile[][] Map;
    Player Player;

    public ArrayList<Entity> EntityList;
    /*
    public Enemy(int entityNum) {
        EntityList = new ArrayList<>();
        for (int i = 0; i < entityNum; i++) {
            EntityList.add(new Entity());
        }
    }*/
    public Enemy() {
        EntityList = new ArrayList<>();
    }
    public void AddEntity(Pair coord) {
        EntityList.add(new Entity(coord));

    }
    public class Entity {
        Pair position;
        public Entity(Pair pos) {
            position = pos;
        }
        private boolean CheckStatus() {//check if the entity has been killed by the player. return true if alive, else remove from the enemy list
            if(!Map[position.a][position.b].description().equals("enemy")) {
                Destroy();
                return false;
            } else {
                return true;
            }
        }

       /*private void move() {
            // somehow find the shortest path to the player, using A* and move by one block?
            // nah this is too complicated. Instead, make the movements random.
            This method is going to be moved to world in order to exploit the same random
        }*/
        private void Destroy() {
            EntityList.remove(this);
        }
    }

}
