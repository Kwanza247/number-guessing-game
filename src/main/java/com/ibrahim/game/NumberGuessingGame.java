package com.ibrahim.game;


import javax.tools.Tool;
import java.util.Random;
import java.util.Scanner;


public class NumberGuessingGame {

    record Difficulty (String name, int max, int attempts, int multiplier){}
    sealed interface Result permits TooLow, TooHigh, Correct {}
    record TooLow() implements Result {}
    record TooHigh() implements Result {}
    record Correct() implements Result {}

    static Scanner scanner = new Scanner(System.in);
    static Random random = new Random();

    public static void main(String[] args) {
        System.out.println("==== Number Guessing Game ====");
        int totalScore = 0;
        boolean playing = true;

        while (playing){
            Difficulty level = chooseDifficulty();
            int score = playRound(level);
            totalScore += score;
            System.out.println("Round score: "+ score + " | Total Score: "+ totalScore);
            playing = askPlayAgain();
        }
        System.out.println("Thank you for playing! Final Score: "+ totalScore);
    }

    private static boolean askPlayAgain() {
        System.out.println("Play again? (y/n): ");
        return scanner.nextLine().trim().equalsIgnoreCase("y");
    }

    private static int playRound(Difficulty level) {
        int secret = random.nextInt(level.max()) + 1;
        System.out.println(level.name() + ": guess from 1 to "+ level.max());
        for(int left = level.attempts(); left > 0; left--){
            int guess = readNumber("Guess ("+ left + " left ): ", 1,
                    level.max());
            Result result = check(guess, secret);
            String message = switch (result){
                case TooLow low -> "Too Low!";
                case TooHigh high -> "Too High!";
                case Correct correct -> "Correct!";
            };
            System.out.println(message);
            if(result instanceof Correct){
                return left * 10 * level.multiplier();
            }
        }
        System.out.println("Out of attempts. the number was "+ secret);
        return 0;
    }

    private static int readNumber(String prompt, int min, int max) {
        while(true){
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try{
                int number = Integer.parseInt(input);
                if(number >= min && number <= max){
                    return number;
                }
                System.out.println("Enter a number from "+ min+ " to "+ max+ ".");
            }catch(NumberFormatException e){
                System.out.println("This is a not a whole number. Try again");
            }
        }
    }

    private static Difficulty chooseDifficulty() {
        System.out.println("\n1) Easy 2) Medium 3) Hard");
        int choice = readNumber("Choose Level: ", 1, 3);

        return switch (choice){
            case 1 -> new Difficulty("Easy", 50, 10, 1);
            case 2 -> new Difficulty("Medium", 100, 7, 2);
            default -> new Difficulty("Hard", 200, 8, 3);
        };
    }

    private static Result check(int guess, int secret){
        if(guess < secret){
            return new TooLow();
        } else if(guess > secret){
            return new TooHigh();
        } else{
            return new Correct();
        }
    }
}
