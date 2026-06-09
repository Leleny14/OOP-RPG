import java.io.Serializable;

/**
 * Model class representing a unique user account within the system architecture.
 * Implements Serializable to allow complete data transfer and future-proof object state mapping.
 */
public class User implements Serializable {

    // Explicit serialVersionUID ensures structural integrity across different compilation versions
    private static final long serialVersionUID = 1L;

    // Encapsulated data fields enforcing structural data hiding rules
    private String login;
    private String password;
    private Character character; // Polymorphic reference linking the account to its in-game entity

    /**
     * Parameterized constructor providing initial identity data states.
     * * @param login    The immutable identification string for the account.
     * @param password The authentication string verifying ownership of the record.
     */
    public User(String login, String password) {
        this.login = login;
        this.password = password;
    }

    // ==========================================
    // ACCESSOR AND MUTATOR PROCEDURES (ENCAPSULATION)
    // ==========================================

    public String getLogin() {
        return login;
    }

    public String getPassword() {
        return password;
    }

    public Character getCharacter() {
        return character;
    }

    public void setCharacter(Character character) {
        this.character = character;
    }
}