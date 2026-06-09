import java.util.Random;

/**
 * Concrete implementation representing the high-tier, specialized Demon monster class.
 * Inherits fundamental structural state fields directly from the Monster parent class.
 * Leverages explicit exponential-leaning multipliers to dynamically scale higher threat
 * vectors and premium reward pools based on the level assigned during instance initialization.
 */
public class Demon extends Monster {

    // Internal instance tool for utility randomization procedures if required
    Random random = new Random();

    /**
     * Parameterized constructor mapping attribute scaling layouts upon object instantiation.
     * Passes raw identification data back to the base architecture via super execution.
     * @param name  The classification taxonomy designation passed to the parent constructor.
     * @param level The scaling variable used to compute balanced metrics for this subclass type.
     */
    public Demon(String name, int level) {

        super(name, level); // Delegating entity configuration to the base superclass

        // Algorithmic linear-scaling equations tailored for the high-tier Demon archetype balance
        this.life = this.level * 11;
        this.exp = this.level * 8;
        this.damage = this.level * 9;
        this.gold = this.level * 10;
    }
}