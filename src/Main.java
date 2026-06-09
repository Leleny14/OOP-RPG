import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Random;
import java.util.Scanner;
import java.io.*;

import static java.lang.Math.random;

/**
 * Main class containing the core logic and execution loops for the Java RPG Game.
 * This structure implements multi-tier state machines, input validation,
 * object state serialization, and decoupled sub-systems.
 */
public class Main {

    public static void main(String[] args) {

        // State control and navigational flags
        int optionmenu;
        int optionplay;
        boolean isfighting = false;
        boolean isrunning = true;
        boolean isplaying = false;
        boolean isshoping = false;
        boolean run;
        User activeUser = null;
        Character player = null;
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        // ==========================================
        // STAGE 1: AUTHENTICATION AND ACCOUNT MANAGEMENT
        // ==========================================
        while (isrunning && activeUser == null) {
            System.out.println("1- Login\n2- Register Account & Character\n3- EXIT");

            int option = 0;
            try {
                option = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Invalid numeric input format.");
                scanner.nextLine(); // Flushes the invalid stream buffer to mitigate endless looping
                continue;
            }

            switch (option) {
                case 1 -> { // LOGIN PROCESS
                    System.out.print("Enter login: ");
                    scanner.nextLine(); // Clear scanner trailing newline buffer
                    String login = scanner.next().trim();
                    System.out.print("Enter password: ");
                    String password = scanner.next().trim();

                    // IO Read Operation wrapped via external Data-tier execution
                    player = SaveManager.loadGame(login);

                    if (player != null) {
                        activeUser = new User(login, password);
                        activeUser.setCharacter(player);
                    } else {
                        System.out.println("Account not found or password incorrect.");
                    }
                }

                case 2 -> { // REGISTRATION AND INITIAL CHARACTER PROVISIONING
                    System.out.print("Create login: ");
                    scanner.nextLine(); // Clear scanner trailing newline buffer
                    String newLogin = scanner.next().trim();
                    System.out.print("Create password: ");
                    String newPassword = scanner.next().trim();

                    activeUser = new User(newLogin, newPassword);

                    System.out.println("\n--- CHARACTER CREATION ---");
                    System.out.println("Choose your class:");
                    System.out.println("1- Warrior");
                    System.out.println("2- Mage");

                    int classChoice = 0;
                    try {
                        classChoice = scanner.nextInt();
                    } catch (InputMismatchException e) {
                        System.out.println("Critical Exception: Input must match valid subclass options.");
                        scanner.nextLine(); // Clear buffer garbage
                        activeUser = null; // Revert instantiation state
                        continue;
                    }

                    System.out.print("Enter your Character's name: ");
                    String charName = scanner.next();

                    // Polymorphic instantiation based on evaluated type runtime input
                    if (classChoice == 1) {
                        player = new Warrior(charName, 1);
                    } else {
                        player = new Mage(charName, 1);
                    }

                    activeUser.setCharacter(player);

                    // Immediate data persistence mapping post-initialization
                    SaveManager.saveGame(player, activeUser.getLogin());
                    System.out.println("Account and Character created successfully!");
                }

                case 3 -> isrunning = false;

                default -> System.out.println("Selected value falls outside acceptable domain boundaries.");
            }
        }

        // ==========================================
        // STAGE 2: SUB-SYSTEM ROUTING AND PRIMARY GAMEPLAY ENGINE
        // ==========================================
        if (activeUser != null && player != null) {
            boolean isPlaying = true;

            System.out.println("\nStarting game with " + player.name + " Lvl " + player.getLevel());
            while (isrunning) {
                System.out.println("*****************************************");
                System.out.println("--------Welcome to java RPG--------------");
                System.out.println("*****************************************");
                System.out.println("1- Play\n2- Logout\n3- Shop\n4- EXIT");
                System.out.println("Chose an option");

                try {
                    optionmenu = scanner.nextInt();
                } catch (InputMismatchException e) {
                    System.out.println("Error processing navigation input stream.");
                    scanner.nextLine(); // Sanitize standard input buffer
                    continue;
                }

                switch (optionmenu) {

                    case 1 -> { // ENEMY GENERATION AND INTERACTIVE ENCOUNTER ENGINE
                        isplaying = true;

                        while (isplaying) {
                            List<Monster> enemy = new ArrayList<>();
                            enemy.clear();
                            enemy.add(randomspawn()); // Polymorphic population of runtime entity types

                            Monster currentenemy = enemy.get(0);

                            System.out.println("*****************************************");
                            System.out.println("A level " + currentenemy.level + " " + currentenemy.name + " have appeared");
                            System.out.println("*****************************************");

                            System.out.println("1- Fight\n2- Run\n3- Menu\n4- EXIT");
                            System.out.println("Chose an option");

                            try {
                                optionplay = scanner.nextInt();
                            } catch (InputMismatchException e) {
                                System.out.println("Malformed numeric response code.");
                                scanner.nextLine();
                                continue;
                            }

                            switch (optionplay) {

                                case 1 -> { // COMBAT DELEGATION
                                    startfight(currentenemy, player);
                                }
                                case 2 -> { // EVASION RANDOMIZATION FLOW
                                    run = random.nextBoolean();
                                    if (run) {
                                        System.out.println("You have escaped");
                                    } else {
                                        System.out.println("You can't run, go fight");
                                        startfight(currentenemy, player);
                                    }
                                }
                                case 3 -> { // ROUTE TERMINATION BACK TO PRIMARY DASHBOARD
                                    isplaying = false;
                                }
                                case 4 -> { // PERSISTENT STATE SAVING AND PROGRAM TERMINATION
                                    isplaying = false;
                                    isrunning = false;
                                    SaveManager.saveGame(player, activeUser.getLogin());
                                    isPlaying = false;
                                    System.out.println("Logged out.");
                                }

                                default -> System.out.println("ERROR-------");

                            }
                        }

                    }
                    case 2 -> isrunning = false; // DEAUTHENTICATION ROUTE

                    case 3 -> shop(player); // COMMERCE SYSTEM MAPPING

                    case 4 -> { // GRACEFUL LOGOUT ROUTE WITH AUTOMATIC FLUSHING TO DISK
                        isrunning = false;
                        SaveManager.saveGame(player, activeUser.getLogin());
                        isPlaying = false;
                        System.out.println("Logged out.");
                    }
                    default -> System.out.println("Error-----");

                }
            }
        }
    }

    /**
     * Factory-style generator utility to handle weighted generation and allocation
     * of polymorphic structures derived from the base parent Monster class.
     */
    public static Monster randomspawn(){
        Random random = new Random();
        int spawnnumber = random.nextInt(101);
        int spawnlevel = random.nextInt(1, 10);

        // Algorithmic layout based on custom rarity percentages
        if (spawnnumber <= 50){
            return new Imp("imp", spawnlevel);
        } else if (spawnnumber >= 91) {
            return new Demon("demon", spawnlevel);
        } else {
            return new Skeleton("skeleton", spawnlevel);
        }
    }

    /**
     * Manages combat calculation routines, state variations, life points adjustments,
     * rewards, and penalty behaviors through cyclical turn loops.
     */
    public static void startfight(Monster currentEnemy, Character player){
        boolean runningfight = true;
        boolean run;
        int optionfight;
        Scanner scanner = new Scanner(System.in);
        Random random = new Random();

        while (runningfight){
            System.out.println("The enemy " + currentEnemy.name + " is in front of you." );
            System.out.println("He have " + currentEnemy.life + " points of life");
            System.out.println("You have " + player.life + " points of life!");
            System.out.println("What will you do?\n1- Fight\n2- Run\n3- Stats");
            System.out.println("Pick an option: ");

            try {
                optionfight = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Invalid numeric action type.");
                scanner.nextLine();
                continue;
            }

            switch (optionfight){

                case 1 -> { // MUTUAL DAMAGE INTERACTION LOOP
                    player.atack(currentEnemy);
                    System.out.println("The " + currentEnemy.name + " take " + player.getDamage() + " damage points!");
                    currentEnemy.monsteratack(player);
                    System.out.println("You took " + currentEnemy.damage + " points of damage!");
                    System.out.println("RESULTS-------------");
                    System.out.println(currentEnemy.name + " life = " + currentEnemy.life);
                    System.out.println("Your life = " + player.fightlife);
                }

                case 2 -> { // RUN CHANCE EVALUATION MATRIX DURING COMBAT OVERLAYS
                    run = random.nextBoolean();
                    if (run){
                        System.out.println("You run from " + currentEnemy.name);
                        runningfight = false;
                    } else {
                        currentEnemy.monsteratack(player);
                        System.out.println("You took " + currentEnemy.damage + " points of damage!");
                        System.out.println("RESULTS-------------");
                        System.out.println(currentEnemy.name + " life = " + currentEnemy.life);
                        System.out.println("Your life = " + player.fightlife);
                    }
                }

                case 3 -> { // READ-ONLY CONSOLE LOG FOR RELEVANT INSTANCE STATS
                    System.out.println("Gold coins: " + player.gold);
                    System.out.println("Exp points: " + player.getCurrentExp());
                }

                default -> System.out.println("ERROR-----");

            }

            // CRITICAL VALUE BREAKCHECKS AND EVALUATION
            if (player.fightlife <= 0){ // CHARACTER DEFEAT STATE CONFIGURATION
                System.out.println("You die, try another time!!\nYou lose 3 gold coins");
                player.gold = player.gold - 3;
                player.fightlife = player.life; // Restore structural dynamic combat health
                runningfight = false;
            }
            if (currentEnemy.life <= 0){ // VICTORY CRITERIA CONFIGURATION AND FLUSHING REWARDS
                player.gold = currentEnemy.gold + player.gold;
                System.out.println("You win, grab your xp and gold coins");
                System.out.println("You got " + currentEnemy.gold + " gold coins!!");
                gainExp(player, currentEnemy.exp);
                player.fightlife = player.life; // Refresh baseline combat life parameters
                runningfight = false;
            }
        }
    }

    /**
     * Progression engine calculation algorithm. Adjusts current experience points pool
     * and handles level scaling triggers iteratively when hitting metadata walls.
     */
    public static void gainExp(Character player, int expGained) {
        int newExp = player.getCurrentExp() + expGained;
        player.setCurrentExp(newExp);
        System.out.println("You gained " + expGained + " XP! Total: " + player.getCurrentExp() + "/" + player.getNextLevelExp());

        // Level Up cascading iteration evaluating potential multicount steps
        while (player.getCurrentExp() >= player.getNextLevelExp()) {
            int remainingExp = player.getCurrentExp() - player.getNextLevelExp();
            player.setCurrentExp(remainingExp);

            player.setLevel(player.getLevel() + 1);
            System.out.println("--- LEVEL UP! --- You are now level " + player.getLevel() + "!");

            // Power progression equation mapping scalable boundaries
            int newMeta = (int) (100 * Math.pow(player.getLevel(), 1.5));
            player.setNextLevelExp(newMeta);

            player.updateStats(); // Internal recalculation of health, armor and attack variables

            System.out.println("Next level requirement: " + player.getNextLevelExp() + " XP.");
        }
    }

    /**
     * Handles in-game economy mechanics. Takes a specific character customer entity,
     * reads financial fields, balances parameters, and pushes modifications to stats.
     */
    public static void shop(Character custumer){
        int optionshop1;
        int optionshop2;
        boolean runningshop = true;
        boolean isshoping = true;
        Scanner scanner = new Scanner(System.in);

        while (runningshop) {
            System.out.println("*****************************************");
            System.out.println("WELCOME TO THE RPG SHOP!!!!");
            System.out.println("*****************************************");
            System.out.println("1- Buy\n2- EXIT");

            try {
                optionshop1 = scanner.nextInt();
            } catch (InputMismatchException e) {
                System.out.println("Merchant Exception: Selection syntax must be matching valid integer tokens.");
                scanner.nextLine();
                continue;
            }

            switch (optionshop1){

                case 1 -> {
                    while (isshoping){
                        System.out.println("YOU HAVE " + custumer.gold + " GOLD COINS!!!!!!!");
                        System.out.println("OPTIONS----------");
                        System.out.println("""
                                1- Iron Armor(100 gold coins)
                                2- Damage Rune(500 gold coins)
                                3- GOD ARMOR(1000 gold coins)
                                4- GOD BLESSING(2000 gold)
                                5- EXIT
                                """);

                        try {
                            optionshop2 = scanner.nextInt();
                        } catch (InputMismatchException e) {
                            System.out.println("Invalid transactional type index.");
                            scanner.nextLine();
                            continue;
                        }

                        switch (optionshop2) {

                            case 1 -> { // ITEM PACK A TRANSACTION
                                if (custumer.gold >= 100) {
                                    custumer.gold = custumer.gold - 100;
                                    custumer.life = custumer.life + 15;
                                    System.out.println("You bought the Iron Armor and get 15 points of life!!!!");
                                } else {
                                    System.out.println("You don't have gold, poor boy");
                                }
                            }

                            case 2 -> { // ITEM PACK B TRANSACTION
                                if (custumer.gold >= 500) {
                                    custumer.gold = custumer.gold - 500;
                                    custumer.damage = custumer.damage + 10;
                                    System.out.println("You bought the Damage Rune and get 10 points of damage!!!!");
                                } else {
                                    System.out.println("You don't have gold, poor boy");
                                }
                            }

                            case 3 -> { // ITEM PACK C TRANSACTION
                                if (custumer.gold >= 1000) {
                                    custumer.gold = custumer.gold - 1000;
                                    custumer.life = custumer.life + 100;
                                    System.out.println("You bought the GOD ARMOR and get 100 points of life!!!!");
                                } else {
                                    System.out.println("You don't have gold, poor boy");
                                }
                            }

                            case 4 -> { // ITEM PACK D TRANSACTION
                                if (custumer.gold >= 2000) {
                                    custumer.gold = custumer.gold - 2000;
                                    custumer.damage = custumer.damage + 100;
                                    System.out.println("You bought the GOD BLESSING and get 100 points of damage!!!!");
                                } else {
                                    System.out.println("You don't have gold, poor boy");
                                }
                            }

                            case 5 -> { // REVERT TRANSACTIONAL DISPLAY FLAGS
                                isshoping = false;
                                runningshop = false;
                            }

                            default -> System.out.println("Value selected doesn't link to a designated product matrix.");
                        }
                    }
                }

                case 2 -> runningshop = false;

                default -> System.out.println("ERROR---------");
            }
        }
    }

    /**
     * Sub-Tier nested subsystem handling data stream integration.
     * Implements explicit Object Serialization mechanisms and safe stream teardowns.
     */
    public static class SaveManager {

        /**
         * Serializes an instances' state attributes straight into an external flat file.
         * Protects system pipelines using an isolated IO try-catch structure.
         */
        public static void saveGame(Character player, String login) {

            String nomeArquivo = login.trim().toLowerCase() + ".dat";
            File arquivo = new File(nomeArquivo);

            // Manual Resource Allocation with clean safety-block exception processing
            try {
                FileOutputStream fileOut = new FileOutputStream(arquivo);
                ObjectOutputStream out = new ObjectOutputStream(fileOut);

                out.writeObject(player); // Frozen object state transmission to storage device

                out.close();
                fileOut.close();
                System.out.println("\n--- Game has been saved successfully! ---");

            } catch (IOException e) {
                System.out.println("\n[ERROR] Failed to save game: " + e.getMessage());
                e.printStackTrace();
            }
        }

        /**
         * Loads a localized raw stream from memory, parsing it back into a valid entity object.
         * Validates source anomalies and multi-catch parameters.
         */
        public static Character loadGame(String login) {
            String nomeArquivo = login.trim().toLowerCase() + ".dat";
            File arquivo = new File(nomeArquivo);

            // Short-circuit evaluations preventing execution if no target path records match
            if (!arquivo.exists()) {
                return null;
            }

            try {
                FileInputStream fileIn = new FileInputStream(arquivo);
                ObjectInputStream in = new ObjectInputStream(fileIn);

                // Re-constitutes state context explicitly downcasting generic entries back to Character
                Character loadedPlayer = (Character) in.readObject();

                in.close();
                fileIn.close();
                System.out.println("\n--- Successful loading! Welcome back, " + loadedPlayer.name + " ---");

                return loadedPlayer;

            } catch (IOException | ClassNotFoundException e) {
                System.out.println("\n[ERROR] Save file is corrupted.");
                return null;
            }
        }
    }
}