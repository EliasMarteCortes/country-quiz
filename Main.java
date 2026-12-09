import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Random;
import java.util.Collections;

public class Main {
    static ArrayList<Country> countries = new ArrayList<>();
    static Scanner input = new Scanner(System.in);
    static Random random = new Random();
    static int totalScore = 0;

    public static void main(String[] args) throws FileNotFoundException {
        loadCountries();
        System.out.println("Loaded " + countries.size() + " countries.");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = input.nextLine();

            if (choice.equals("1")) {
                totalScore += playClues();
            } 
            else if (choice.equals("2")) {
                totalScore += playComputerGuesses();
            }
            else if (choice.equals("3")) {
                totalScore += playCountryHunt();
            }
            else if (choice.equals("4")) {
                running = false;
                System.out.println("Final score: " + totalScore + ". Thanks for playing!");
            } 
            else {
                System.out.println("Please enter 1, 2, 3, or 4.");
            }
        }
    }

    public static void printMenu() {
        System.out.println();
        System.out.println("===== COUNTRY QUIZ ===== Score: " + totalScore);
        System.out.println("1. Guess from clues");
        System.out.println("2. Computer guesses your country");
        System.out.println("3. Country Hunt");
        System.out.println("4. Quit");
        System.out.print("Choose an option: ");
    }

    public static int playClues() {
        Country secret = randomCountry();
        String[] clues = {
            "It's in " + secret.getRegion() + ".",
            "More specifically, it's in " + secret.getSubregion() + ".",
            "Language(s): " + secret.getLanguages() + ".",
            "Its capital starts with " + secret.getCapital().charAt(0) + ".",
            "Its capital is " + secret.getCapital() + "."
        };

        System.out.println("\n--- GUESS FROM CLUES ---");
        for (int i = 0; i < clues.length; i++) {
            System.out.println("Clue " + (i + 1) + ": " + clues[i]);
            System.out.print("Your guess: ");
            String guess = input.nextLine();

            if (guess.equalsIgnoreCase(secret.getName())) {
                int points = clues.length - i;
                System.out.println("Correct! +" + points + " points.");
                return points;
            }
            System.out.println("Nope!");
        }
        System.out.println("Out of clues. It was " + secret.getName() + ".");
        return 0;
    }

    public static int playComputerGuesses() {
        System.out.println("\n--- COMPUTER GUESSES ---");
        int questions = 0;
        int maxQuestions = 10;
        System.out.println("Think of a country. I have " + maxQuestions + " questions to guess it!");

        ArrayList<Country> shuffled = new ArrayList<>(countries);
        Collections.shuffle(shuffled);

        ArrayList<String> regions = new ArrayList<>();
        for (Country c : shuffled) {
            if (!regions.contains(c.getRegion())) {
                regions.add(c.getRegion());
            }
        }

        String yourRegion = "";
        for (String region : regions) {
            questions++;
            if (askYesNo("Is it in " + region + "?")) {
                yourRegion = region;
                break;
            }
        }

        ArrayList<String> subregions = new ArrayList<>();
        for (Country c : shuffled) {
            if (c.getRegion().equals(yourRegion) && !subregions.contains(c.getSubregion())) {
                subregions.add(c.getSubregion());
            }
        }

        String yourSubregion = "";
        for (String sub : subregions) {
            questions++;
            if (askYesNo("Is it in " + sub + "?")) {
                yourSubregion = sub;
                break;
            }
        }

        for (Country c : shuffled) {
            if (c.getSubregion().equals(yourSubregion)) {
                if (questions >= maxQuestions) {
                    break;
                }
                questions++;
                if (askYesNo("Is it " + c.getName() + "?")) {
                    System.out.println("I got it in " + questions + " questions! You get " + questions + " points.");
                    return questions;
                }
            }
        }

        System.out.println("I'm out of questions! You win. +20 points.");
        return 20;
    }

    public static int playCountryHunt() {
        Country secret = randomCountry();
        System.out.println("\n--- COUNTRY HUNT ---");
        System.out.println("Guess the mystery country in 6 tries.");

        int tries = 0;
        while (tries < 6) {
            System.out.print("Guess " + (tries + 1) + ": ");
            Country guess = findCountry(input.nextLine());

            if (guess == null) {
                System.out.println("That country isn't on the list. Try again.");
            } 
            else if (guess == secret) {
                int points = 6 - tries;
                System.out.println("Correct! +" + points + " points.");
                return points;
            } 
            else {
                tries++;
                System.out.println(guess.getName() + " is about " + distanceKm(guess, secret) + " km away. Go " + direction(guess, secret) + ".");
            }
        }
        System.out.println("Out of tries. It was " + secret.getName() + ".");
        return 0;
    }

    public static int distanceKm(Country a, Country b) {
        double latDiff = a.getLatitude() - b.getLatitude();
        double lonDiff = a.getLongitude() - b.getLongitude();
        double degrees = Math.sqrt(latDiff * latDiff + lonDiff * lonDiff);
        return (int) (degrees * 111);
    }

    public static String direction(Country from, Country to) {
        String result = "";
        if (to.getLatitude() > from.getLatitude() + 5) {
            result = "north";
        } 
        else if (to.getLatitude() < from.getLatitude() - 5) {
            result = "south";
        }
        if (to.getLongitude() > from.getLongitude() + 5) {
            result = result + "east";
        } 
        else if (to.getLongitude() < from.getLongitude() - 5) {
            result = result + "west";
        }
        if (result.equals("")) {
            result = "close by";
        }
        return result;
    }

    public static Country findCountry(String name) {
        for (Country c : countries) {
            if (c.getName().equalsIgnoreCase(name.trim())) {
                return c;
            }
        }
        return null;
    }

    public static Country randomCountry() {
        int index = random.nextInt(countries.size());
        return countries.get(index);
    }

    public static boolean askYesNo(String question) {
        while (true) {
            System.out.print(question + " (y/n): ");
            String answer = input.nextLine().toLowerCase();
            if (answer.equals("y")) {
                return true;
            } else if (answer.equals("n")) {
                return false;
            }
            System.out.println("Please type y or n.");
        }
    }

    public static void loadCountries() throws FileNotFoundException {
        Scanner file = new Scanner(new File("countries.csv"));
        file.nextLine();
        while (file.hasNextLine()) {
            String[] parts = file.nextLine().split(",");
            String name = parts[0];
            String capital = parts[1];
            String region = parts[2];
            String subregion = parts[3];
            String languages = parts[4];
            boolean landlocked = parts[5].equals("yes");
            double latitude = Double.parseDouble(parts[6]);
            double longitude = Double.parseDouble(parts[7]);

            countries.add(new Country(name, capital, region, subregion, languages, landlocked, latitude, longitude));
        }
        file.close();
    }
}
