package LoadGenerator.Generators;

import LoadGenerator.ServiceCommand;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.net.http.HttpRequest;
import java.util.Random;

public abstract class RequestGenerator {
    private final Random rand;
    protected final JsonMapper mapper = new JsonMapper();

    private static final char [] ALPHANUMERIC = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789".toCharArray();
    protected final static int maxIntValue = 1_000_000; // Max value to use for int generation
    protected final static float maxFloatValue = 200f;
    protected final static int stringLen = 10;

    public RequestGenerator(Random rand) {
        this.rand = rand;
    }

    /**
     * Constructs a request for the generator's associated service using the given command type.
     * @param command The command/method to generate a request for
     * @return A constructed request with random values for the given command/method type.
     */
    public HttpRequest buildRequest(ServiceCommand command) {
        throw new UnsupportedOperationException("Method is not implemented");
    }

    /**
     * Generates a random integer in the range [0, maxIntValue).
     * @return A randomly generated integer in the between 0 (inclusive) and maxIntValue (exclusive).
     */
    protected int randInt() { return randInt(rand); }

    /**
     * Generates a random integer in the range [0, maxIntValue) using the given Random generator.
     * @param rand Random generator to use
     * @return A randomly generated integer in the between 0 (inclusive) and maxIntValue (exclusive).
     */
    protected static int randInt(Random rand) { return rand.nextInt(maxIntValue); }

    /**
     * Generates a random float in the range [0, maxFloatValue).
     * @return A randomly generated float in the between 0 (inclusive) and maxFloatValue (exclusive).
     */
    protected float randFloat() { return randFloat(rand); }

    /**
     * Generates a random float in the range [0, maxFloatValue).
     * @param rand Random generator to use
     * @return A randomly generated float in the between 0 (inclusive) and maxFloatValue (exclusive).
     */
    protected static float randFloat(Random rand) { return rand.nextFloat(maxFloatValue); }

    /**
     * Generates a random string of length stringLen.
     * @return A randomly generated string of length stringLen.
     */
    protected String randString(){
        return randString(rand);
    }

    /**
     * Generates a random string of length stringLen.
     * @param rand Random generator to use
     * @return A randomly generated string of length stringLen.
     */
    protected static String randString(Random rand){
        StringBuilder r = new StringBuilder();
        for(int i = 0 ;i < stringLen; i++){
            int index = rand.nextInt(ALPHANUMERIC.length);
            r.append(ALPHANUMERIC[index]);
        }
        return r.toString();
    }
}
