import java.io.Serializable;

/**
 * Base abstract class serving as the core blueprint for all playable hero classes.
 * Implements Serializable to facilitate deep entity state persistence across sessions.
 * Employs protected access modifiers to permit safe structural inheritance by subclasses.
 */
public abstract class Character implements Serializable {

    // Ensures object bytecode consistency during the data stream deserialization process
    private static final long serialVersionUID = 1L;

    // Core entity state attributes protected for sub-tier data access
    protected String name;
    protected double life;
    protected double fightlife; // Tracks volatile health variations dynamically inside combat layers
    protected int level;
    protected double damage;
    protected double gold;
    protected int currentExp = 0;
    protected int nextLevelExp = 100;

    /**
     * Polymorphic base constructor managing initial state distribution routines.
     * * @param name  The designation identifier assigned to the entity instance.
     * @param level The initial progression tier placement for the entity.
     */
    public Character(String name, int level){
        this.name = name;
        this.level = level;
        this.fightlife = this.life; // Syncs combat life to maximum limits at instantiation
    }

    /**
     * Abstract hook design pattern intended to be overridden by explicit subclasses
     * (e.g., Mage, Warrior) to handle specific tier-based scaling distributions.
     */
    public void updateStats() {}

    // ==========================================
    // COMBAT AND OPERATIONAL LOGIC PROCEDURES
    // ==========================================

    public double getDamage() {
        return this.damage;
    }

    /**
     * Executes an offensive transaction against a targeted non-playable entity.
     * Direct field adjustments bypass complex routing for high performance calculation loops.
     * * @param target The active Monster entity instance processing incoming damage values.
     */
    public void atack(Monster target){
        target.life = target.life - this.getDamage();
    }

    // ==========================================
    // DATA ACCESSIBILITY ENCAPSULATION LAYERS
    // ==========================================

    public int getCurrentExp(){
        return currentExp;
    }

    public void setCurrentExp(int currentExp) {
        this.currentExp = currentExp;
    }

    public int getNextLevelExp() {
        return nextLevelExp;
    }

    public void setNextLevelExp(int nextLevelExp) {
        this.nextLevelExp = nextLevelExp;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }
}