package com.example.flashcardpro;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;
import java.time.LocalDate;
import java.util.List;

public class FlashcardTest {

    private Flashcard flashcard;
    private Deck deck;

    @BeforeEach
    void setUp() {
        flashcard = new Flashcard("What is Java?", "A programming language");
        deck = new Deck();
    }

    @Test
    void testFlashcardCreation() {
        assertEquals("What is Java?", flashcard.getQuestion());
        assertEquals("A programming language", flashcard.getAnswer());
        assertEquals(1, flashcard.getBox()); // Should start in box 1
        assertEquals(LocalDate.now(), flashcard.getNextReviewDate());
    }

    @Test
    void testMarkCorrect() {
        // Initially in box 1
        assertEquals(1, flashcard.getBox());

        // Mark correct should move to box 2
        flashcard.markCorrect();
        assertEquals(2, flashcard.getBox());
        assertEquals(LocalDate.now().plusDays(2), flashcard.getNextReviewDate());

        // Mark correct again should move to box 3
        flashcard.markCorrect();
        assertEquals(3, flashcard.getBox());
        assertEquals(LocalDate.now().plusDays(4), flashcard.getNextReviewDate());
    }

    @Test
    void testMarkIncorrect() {
        // Move to box 3 first
        flashcard.markCorrect();
        flashcard.markCorrect();
        assertEquals(3, flashcard.getBox());

        // Mark incorrect should reset to box 1
        flashcard.markIncorrect();
        assertEquals(1, flashcard.getBox());
        assertEquals(LocalDate.now().plusDays(1), flashcard.getNextReviewDate());
    }

    @Test
    void testLeitnerSystemIntervals() {
        Flashcard card = new Flashcard("Test", "Answer");

        // Box 1 -> 1 day
        card.setBox(1);
        card.markCorrect();
        assertEquals(LocalDate.now().plusDays(1), card.getNextReviewDate());

        // Box 2 -> 2 days
        card.setBox(2);
        card.markCorrect();
        assertEquals(LocalDate.now().plusDays(2), card.getNextReviewDate());

        // Box 3 -> 4 days
        card.setBox(3);
        card.markCorrect();
        assertEquals(LocalDate.now().plusDays(4), card.getNextReviewDate());

        // Box 4 -> 7 days
        card.setBox(4);
        card.markCorrect();
        assertEquals(LocalDate.now().plusDays(7), card.getNextReviewDate());

        // Box 5 -> 14 days (mastered)
        card.setBox(5);
        card.markCorrect();
        assertEquals(LocalDate.now().plusDays(14), card.getNextReviewDate());
        assertEquals(5, card.getBox()); // Should stay at 5
    }

    @Test
    void testFlashcardComparable() {
        Flashcard card1 = new Flashcard("Q1", "A1");
        Flashcard card2 = new Flashcard("Q2", "A2");

        card1.setNextReviewDate(LocalDate.now().plusDays(1));
        card2.setNextReviewDate(LocalDate.now().plusDays(3));

        assertTrue(card1.compareTo(card2) < 0); // card1 should come before card2
    }

    @Test
    void testFlashcardEquals() {
        Flashcard card1 = new Flashcard("Same Question", "Same Answer");
        Flashcard card2 = new Flashcard("Same Question", "Same Answer");
        Flashcard card3 = new Flashcard("Different", "Answer");

        assertEquals(card1, card2); // Same question and answer
        assertNotEquals(card1, card3); // Different question
    }
}

class DeckTest {

    private Deck deck;
    private Flashcard card1;
    private Flashcard card2;
    private Flashcard card3;

    @BeforeEach
    void setUp() {
        deck = new Deck();
        card1 = new Flashcard("Question 1", "Answer 1");
        card2 = new Flashcard("Question 2", "Answer 2");
        card3 = new Flashcard("Question 3", "Answer 3");
    }

    @Test
    void testAddCard() {
        assertEquals(0, deck.getTotalCards());

        deck.addCard(card1);
        assertEquals(1, deck.getTotalCards());

        deck.addCard(card2);
        assertEquals(2, deck.getTotalCards());
    }

    @Test
    void testGetDueCards() {
        // Add cards with different review dates
        card1.setNextReviewDate(LocalDate.now().minusDays(1)); // Due yesterday
        card2.setNextReviewDate(LocalDate.now().plusDays(1));  // Due tomorrow
        card3.setNextReviewDate(LocalDate.now());              // Due today

        deck.addCard(card1);
        deck.addCard(card2);
        deck.addCard(card3);

        List<Flashcard> dueCards = deck.getDueCards();
        assertEquals(2, dueCards.size()); // card1 and card3 should be due

        // Should be sorted by review date
        assertEquals(card1, dueCards.get(0)); // Yesterday (earliest)
        assertEquals(card3, dueCards.get(1)); // Today
    }

    @Test
    void testCountMasteredCards() {
        // Initially no mastered cards
        assertEquals(0, deck.countMasteredCards());

        // Add cards with different box levels
        card1.setBox(5); // Mastered
        card2.setBox(3); // Not mastered
        card3.setBox(5); // Mastered

        deck.addCard(card1);
        deck.addCard(card2);
        deck.addCard(card3);

        assertEquals(2, deck.countMasteredCards());
    }

    @Test
    void testSortCards() {
        // Set different review dates
        card1.setNextReviewDate(LocalDate.now().plusDays(3));
        card2.setNextReviewDate(LocalDate.now().plusDays(1));
        card3.setNextReviewDate(LocalDate.now().plusDays(2));

        deck.addCard(card1);
        deck.addCard(card2);
        deck.addCard(card3);

        deck.sortCards();

        List<Flashcard> allCards = deck.getAllCards();
        assertEquals(card2, allCards.get(0)); // Earliest date first
        assertEquals(card3, allCards.get(1)); // Middle date
        assertEquals(card1, allCards.get(2)); // Latest date last
    }

    @Test
    void testFileIO() {
        // Add some test cards
        card1.setBox(2);
        card1.setNextReviewDate(LocalDate.now().plusDays(2));
        deck.addCard(card1);
        deck.addCard(card2);

        // Save to file
        String filename = "test_deck.txt";
        deck.saveToFile(filename);

        // Create new deck and load
        Deck newDeck = new Deck();
        newDeck.loadFromFile(filename);

        // Verify loaded correctly
        assertEquals(2, newDeck.getTotalCards());
        List<Flashcard> loadedCards = newDeck.getAllCards();

        assertEquals("Question 1", loadedCards.get(0).getQuestion());
        assertEquals("Answer 1", loadedCards.get(0).getAnswer());
        assertEquals(2, loadedCards.get(0).getBox());
    }
}