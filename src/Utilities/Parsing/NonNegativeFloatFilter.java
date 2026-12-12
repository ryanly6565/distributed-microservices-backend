package Utilities.Parsing;

/**
 * Filter used to verify that a float is non-negative during deserialization.
 */
public class NonNegativeFloatFilter {
    @Override
    public boolean equals(Object other) {
        if (other == null) {
            return true;
        }

        var val = (float) other;
        return val < 0;
    }
}
