package com.example.flashcardpro;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.*;
import java.time.LocalDate;
import java.io.FileWriter;
import java.io.IOException;
import java.util.stream.Collectors;

public class Deck {
    private ArrayList<Flashcard> cards;

    public Deck() {
        this.cards = new ArrayList<>();
    }

    public void addCard(Flashcard card) {
        cards.add(card);
    }

    public void saveToFile(String filename) {
        try (FileWriter writer = new FileWriter(filename)) {
            for (Flashcard card : cards) {
                writer.write(card.getQuestion() + "###" +
                        card.getAnswer() + "###" +
                        card.getBox() + "###" +
                        card.getNextReviewDate() + "\n"
                );
            }
        } catch (IOException e) {
            System.out.println("Error saving deck: " + e.getMessage());
        }
    }

    public void loadFromFile(String filename) {
        cards.clear(); // Clear existing cards before loading
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split("###");
                if (parts.length == 4) {
                    String question = parts[0]; // Fixed: removed unnecessary +
                    String answer = parts[1];
                    int box = Integer.parseInt(parts[2]); // Fixed: changed variable name from Box to box
                    LocalDate nextReviewDate = LocalDate.parse(parts[3]);

                    Flashcard card = new Flashcard(question, answer);
                    card.setBox(box);
                    card.setNextReviewDate(nextReviewDate);
                    cards.add(card);
                }
            }
        } catch (IOException e) {
            System.out.println("Error loading deck: " + e.getMessage());
        }
    }

    public void sortCards() {
        Collections.sort(cards);
    }

    public long countMasteredCards() {
        return cards.stream()
                .filter(card -> card.getBox() == 5)
                .count();
    }

    public List<Flashcard> getDueCards() {
        return cards.stream()
                .filter(card -> !card.getNextReviewDate().isAfter(LocalDate.now()))
                .sorted(Comparator.comparing(Flashcard::getNextReviewDate))
                .collect(Collectors.toList());
    }

    public int getTotalCards() {
        return cards.size();
    }

    public List<Flashcard> getAllCards() {
        return new ArrayList<>(cards);
    }
}