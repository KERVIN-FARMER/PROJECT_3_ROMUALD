package byow.Core;

import java.util.ArrayDeque;
import java.util.Queue;

//This class will be dedicated to the creation and storage of tracking inputs qeues
// and seeds and tracking/restitution of games
public class InputTracker {
    private long _seed;
    private String _inputs;
    public InputTracker (long seed) {
        _seed = seed;
        _inputs = "";
    }
    public InputTracker (long seed, String inputs) {
        _inputs = inputs;
        _seed = seed;
    }
}
