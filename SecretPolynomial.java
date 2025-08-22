import java.io.FileReader;
import java.math.BigInteger;
import java.util.*;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

public class SecretPolynomial {
    public static BigInteger decode(String value, int base) {
        return new BigInteger(value, base);
    }

    public static BigInteger lagrangeAtZero(List<Integer> xs, List<BigInteger> ys, int k) {
        BigInteger result = BigInteger.ZERO;
        for (int i = 0; i < k; i++) {
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            for (int j = 0; j < k; j++) {
                if (i != j) {
                    numerator = numerator.multiply(BigInteger.valueOf(-xs.get(j)));
                    denominator = denominator.multiply(BigInteger.valueOf(xs.get(i) - xs.get(j)));
                }
            }
            BigInteger term = ys.get(i).multiply(numerator).divide(denominator);
            result = result.add(term);
        }
        return result;
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java SecretPolynomial <json-file>");
            return;
        }
        String filename = args[0];
        try {
            JSONParser parser = new JSONParser();
            JSONObject obj = (JSONObject) parser.parse(new FileReader(filename));

            JSONObject keys = (JSONObject) obj.get("keys");
            int n = ((Long) keys.get("n")).intValue();
            int k = ((Long) keys.get("k")).intValue();

            List<Integer> xs = new ArrayList<>();
            List<BigInteger> ys = new ArrayList<>();

            for (Object key : obj.keySet()) {
                String keyStr = (String) key;
                if (keyStr.equals("keys")) continue;

                int x = Integer.parseInt(keyStr);
                JSONObject root = (JSONObject) obj.get(keyStr);

                int base = Integer.parseInt((String) root.get("base"));
                String value = (String) root.get("value");

                BigInteger y = decode(value, base);

                xs.add(x);
                ys.add(y);
            }
            List<Integer> xs_k = xs.subList(0, k);
            List<BigInteger> ys_k = ys.subList(0, k);

            BigInteger secret = lagrangeAtZero(xs_k, ys_k, k);

            System.out.println("File: " + filename);
            System.out.println("Secret (c) = " + secret);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
