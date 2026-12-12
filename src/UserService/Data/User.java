package UserService.Data;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Class representing a stored User entity.
 */
public class User {
    public int id;
    public String username;
    public String email;
    private String password;

    public User(int id, String username, String email, String password) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    /**
     * Returns a SHA256 hash of the password.
     * @return SHA256 hash of the password.
     */
    public String getPassword() {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] encoded = md.digest(
                    password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encoded);
        } catch (NoSuchAlgorithmException e) {
            return null;
        }
    }


    /**
     * Updates the user's password to the provided one.
     * @param password new password to use
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Returns whether the given password matches the actual password.
     * @param password The password to check.
     * @return true if the passwords match, false otherwise
     */
    public boolean isPasswordValid(String password) {
        return this.password.equals(password);
    }

    /**
     * Converts an array of bytes representing a SHA256 encoded string into a string.
     * @param hash the array of bytes of the SHA256 encoded hash
     * @return the hex representation of the given hash
     */
    private String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (int i = 0; i < hash.length; i++) {
            String hex = Integer.toHexString(0xff & hash[i]);
            if(hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
