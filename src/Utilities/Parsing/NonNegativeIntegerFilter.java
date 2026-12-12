package Utilities.Parsing;

/**
 * Filter used to verify that an integer is non-negative during deserialization.
 */
public class NonNegativeIntegerFilter {
    @Override
    public boolean equals(Object other) {
        if (other == null) {
            return true;
        }

        int val = (Integer) other;
        return val < 0;
    }
}
