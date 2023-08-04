package byow.Core;

public class Pair {
    public int a;
    public int b;
    public Pair(int _a, int _b) {
        a = _a;
        b = _b;
    }
    public Boolean equals(Pair o) {
        return a == o.a && b == o.b;
    }
}
