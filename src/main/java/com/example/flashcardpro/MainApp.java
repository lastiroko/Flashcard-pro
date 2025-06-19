package com.example.flashcardpro;
import java.util.List;

import java.util.Scanner;

public class MainApp {
    public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    Deck deck = new Deck();

        System.out.println("Welcome to Learn Till you Know!");
        boolean running = true;

        while (running) {
            System.out.println("\nMenu");
            System.out.println("1. Add new flashcard");
            System.out.println("2. review due cards");
            System.out.println("3. Save deck");
            System.out.println("4. Load deck");
            System.out.println("5. Exits");

            System.out.println("Choose an option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1":
                    System.out.println("Enter the question: ");
                    String question = scanner.nextLine();

                    System.out.println("Enter the answer: ");
                    String answer = scanner.nextLine();

                    Flashcard newCard = new Flashcard(question, answer);
                    deck.addCard(newCard);
                    System.out.println("✅ Flashcard added");
                break;
                case "2":
                    deck.sortCards();
                    List<Flashcard> dueCards = deck.getDueCards();
                    if(dueCards.isEmpty()) {
                        System.out.println("🎉 No cards due for review today!");
                    } else {
                        System.out.println("📚 Starting review session (" + dueCards.size() + " cards):");
                    }
                        for (Flashcard card : dueCards){
                            System.out.println("\n🔹 Question: " + card.getQuestion());
                            System.out.println("Press Enter to see the answer... ");
                            scanner.nextLine();

                            System.out.println("💡 Answer: " + card.getAnswer());

                            System.out.println("Did you get  it right? (y/n): ");
                            String response = scanner.nextLine().trim().toLowerCase();

                            if (response.equals("y")) {
                                card.markCorrect();
                                System.out.println("✅ Marked correct. Box: " + card.getBox());
                            } else {
                                card.markIncorrect();
                                System.out.println("❌ Marked incorrect. Back to Box 1.");
                            }
                            System.out.println("\n📈 Review complete!");
                        }
                    System.out.println("🎓 Mastered cards so far: " + deck.countMasteredCards());

                    break;
                case "3":
                    System.out.print("Enter filename to save to (e.g., deck.txt): ");
                    String filename = scanner.nextLine();

                    deck.saveToFile(filename);
                    System.out.println("💾 Deck saved successfully!");
                break;
                case "4":
                    System.out.print("Enter filename to load from (e.g., deck.txt): ");
                    filename = scanner.nextLine();

                    deck.loadFromFile(filename);
                    System.out.println("📂 Deck loaded successfully!");

                    break;
                case "5":
                running = false;
                System.out.println("Goodbye!");
                break;

                default:
                    System.out.println("Invalid choice. Try again.");
                //To be filled: Add card
            }

        }
        scanner.close();
    }
}