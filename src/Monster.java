/**
 * Base parent class serving as the blueprint for all non-playable hostile entities (Monsters).
 * This class exposes protected attributes to enable seamless calculation overlays 
 * across inheriting specialized enemy subclasses.
 */
public class Monster {

    // Structural attributes defining base monster states and reward pools
    protected String name;
    protected double gold;
    protected double life;
    protected int level;
    protected double damage;
    protected int exp;

    /**
     * Parameterized base constructor managing default properties initialization pipelines.
     * @param name  The classification taxonomy name assigned to the instance.
     * @param level The scalability metric used to calculate raw stat distributions.
     */
    public Monster(String name, int level){
        this.name = name;
        this.level = level;
    }

    /**
     * Executes an automated combat calculation matrix against a playable hero instance.
     * Modifies the volatile volatile state field (fightlife) belonging to the target parameter.
     * @param target The active Character entity instance taking the damage calculation.
     */
    public void monsteratack(Character target){
        target.fightlife = target.fightlife - this.damage;
    }
}