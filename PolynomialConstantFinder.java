import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;

public class PolynomialConstantFinder {

    static class Fraction {
        BigInteger num;
        BigInteger den;
        Fraction(BigInteger n, BigInteger d) {
            if (d.equals(BigInteger.ZERO)) throw new ArithmeticException("Zero denominator");
            if (d.signum() < 0) { n = n.negate(); d = d.negate(); }
            BigInteger g = n.gcd(d);
            this.num = n.divide(g);
            this.den = d.divide(g);
        }
        Fraction(long v) { this(BigInteger.valueOf(v), BigInteger.ONE); }
        Fraction(BigInteger v) { this(v, BigInteger.ONE); }
        Fraction add(Fraction o) {
            BigInteger n = this.num.multiply(o.den).add(o.num.multiply(this.den));
            BigInteger d = this.den.multiply(o.den);
            return new Fraction(n, d);
        }
        Fraction mul(Fraction o) {
            return new Fraction(this.num.multiply(o.num), this.den.multiply(o.den));
        }
        Fraction div(Fraction o) {
            if (o.num.equals(BigInteger.ZERO)) throw new ArithmeticException("Divide by zero");
            return new Fraction(this.num.multiply(o.den), this.den.multiply(o.num));
        }
        BigInteger toBigIntegerExact() {
            if (!this.num.mod(this.den).equals(BigInteger.ZERO)) {
                throw new ArithmeticException("Fraction not integer: " + this.num + "/" + this.den);
            }
            return this.num.divide(this.den);
        }
    }

    static BigInteger parseBigIntWithBase(String digits, int base) {
        String s = digits.trim();
        boolean neg = false;
        if (s.startsWith("-")) { neg = true; s = s.substring(1); }
        if (s.length() == 0) return BigInteger.ZERO;
        BigInteger val = new BigInteger(s, base);
        return neg ? val.negate() : val;
    }

    public static void main(String[] args) throws Exception {
        String fname = args.length >= 1 ? args[0] : "input.json";
        JSONParser parser = new JSONParser();
        JSONObject json = (JSONObject) parser.parse(new FileReader(fname));
        JSONObject keys = (JSONObject) json.get("keys");
        int n = Integer.parseInt(keys.get("n").toString());
        int k = Integer.parseInt(keys.get("k").toString());

        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();
        int idx = 0;
        for (int i = 1; i <= n && idx < k; i++) {
            JSONObject point = (JSONObject) json.get(String.valueOf(i));
            if (point == null) continue;
            int base = Integer.parseInt(point.get("base").toString());
            String encoded = point.get("value").toString();
            BigInteger y = parseBigIntWithBase(encoded, base);
            xs.add(i);
            ys.add(y);
            idx++;
        }

        Fraction sum = new Fraction(BigInteger.ZERO, BigInteger.ONE);
        int K = ys.size();
        for (int i = 0; i < K; ++i) {
            Fraction numer = new Fraction(BigInteger.ONE, BigInteger.ONE);
            Fraction denom = new Fraction(BigInteger.ONE, BigInteger.ONE);
            BigInteger xi = BigInteger.valueOf(xs.get(i));
            for (int j = 0; j < K; ++j) {
                if (i == j) continue;
                BigInteger xj = BigInteger.valueOf(xs.get(j));
                numer = numer.mul(new Fraction(xj.negate(), BigInteger.ONE));
                denom = denom.mul(new Fraction(xi.subtract(xj), BigInteger.ONE));
            }
            Fraction li0 = numer.div(denom);
            Fraction term = li0.mul(new Fraction(ys.get(i), BigInteger.ONE));
            sum = sum.add(term);
        }

        BigInteger C = sum.toBigIntegerExact();
        System.out.println(C.toString());
    }
}
