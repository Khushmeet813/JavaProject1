package sports;

public class Player extends Person {
    private String role;

    public Player(String name, int age, String role) {
        super(name, age);
        this.role = role;
    }

    public String getRole() { return role; }

    public String toString() {
        return getName() + " (age " + getAge() + ", " + getRole() + ")";
    }
}
