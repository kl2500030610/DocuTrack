package models;

public class User {
    public int userId;
    public String username;
    public String role;

    public User(int userId, String username, String role) {
        this.userId = userId;
        this.username = username;
        this.role = role;
    }

    @Override
    public String toString() {
        return String.format("User[ID=%d, Username=%s, Role=%s]", userId, username, role);
    }
}
