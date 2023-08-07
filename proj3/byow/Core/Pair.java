package byow.Core;

public class Pair {
    private int a;
    private int b;
    public Pair(int A, int B) {
        a = A;
        b = B;
    }
    public Boolean equals(Pair o) {
        return a == o.a && b == o.b;
    }
    public int getA() {
        return a;
    }
    public int getB() {
        return b;
    }
    public void setA(int a) {
        this.a = a;
    }
    public void setB(int b) {
        this.b = b;
    }
}
