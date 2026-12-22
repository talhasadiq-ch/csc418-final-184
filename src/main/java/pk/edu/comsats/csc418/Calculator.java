package pk.edu.comsats.csc418;

public class Calculator {

    // RegNo 184: K = (184 mod 9) + 2 = 6, C = 184 mod 13 = 2
    static final int K = 6;
    static final int C = 2;

    public int score(int x) {
        return x * K + C;
    }

    public int add(int a, int b) {
        return a + b;
    }

    public int subtract(int a, int b) {
        return a - b;
    }

    public int multiply(int a, int b) {
        return a * b;
    }

    public int divide(int a, int b) {
        if (b == 0) {
            throw new IllegalArgumentException("Cannot divide by zero");
        }
        return a / b;
    }
}
