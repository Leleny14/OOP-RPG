/**
 * Concrete implementation representing the specialized Warrior hero class.
 * Inherits fundamental progression tracking and identities from the Character superclass.
 * Employs structural method overriding to specialize offensive scaling and stats calculation.
 */
public class Warrior extends Character {

    // Unique subclass attribute managing specialized mathematical scaling metrics
    int strenght = 1;

    /**
     * Parameterized constructor handling structural mapping through inheritance tiers.
     * Fully populates state parameters and primes default properties for the concrete type.
     * * @param name  The designation identifier passed down to the inherited constructor.
     * @param level The structural level assignment mapped to the parent instantiation pipeline.
     */
    public Warrior (String name, int level){
        super(name, level); // Delegating execution directly to the parent constructor
        updateStats(); // Direct initialization invocation for setting scaled class variables
        this.damage = 5; // Establishing base class damage modifier properties
    }

    /**
     * Implements specific tier-based scaling distributions for the Warrior profile.
     * Overrides the lifecycle hook from the base class to alter structural properties 
     * mathematically during initializations and runtime level transitions.
     */
    @Override
    public void updateStats() {
        this.strenght = this.strenght * this.level + 1;
        this.life = 15 + this.level * 10;
    }

    /**
     * Resolves the comprehensive offensive output property dynamically.
     * Synthesizes fundamental damage structures with specific attribute scaling logic
     * to fulfill polymorphism design parameters.
     * * @return The final evaluated raw numeric values intended for target interactions.
     */
    @Override
    public double getDamage() {
        return this.damage + (this.strenght * 8);
    }

    /**
     * Executes specialized offensive modifications against a targeted non-playable entity.
     * Overrides standard base behaviors to map structural modifications accurately.
     * * @param target The operational active Monster entity instance processing state changes.
     */
    public void atack(Monster target){
        target.life = target.life - this.getDamage();
    }
}