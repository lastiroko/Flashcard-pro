package com.example.flashcardpro;

import java.time.LocalDate;
import java.util.Objects;

public class Flashcard extends Card implements Comparable<Flashcard> {
    private int box;
    private LocalDate nextReviewDate;

    public Flashcard(String question, String answer) {
        super(question, answer);
        this.box = 1;
        this.nextReviewDate = LocalDate.now();
    }

    @Override
    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }

    @Override
    public String getAnswer() {
        return answer;
    }

    public void setAnswer(String answer) {
        this.answer = answer;
    }

    public int getBox() {
        return box;
    }

    public void setBox(int box) {
        this.box = box;
    }

    public LocalDate getNextReviewDate() {
        return nextReviewDate;
    }

    public void setNextReviewDate(LocalDate date) {
        this.nextReviewDate = date;
    }

    @Override
    public void markCorrect() {
        if (box < 5) {
            box++;
        }
        int daysToAdd = switch (box) {
            case 1 -> 1;
            case 2 -> 2;
            case 3 -> 4;
            case 4 -> 7;
            default -> 14;
        };
        nextReviewDate = LocalDate.now().plusDays(daysToAdd);
    }

    @Override
    public void markIncorrect() {
        box = 1;
        nextReviewDate = LocalDate.now().plusDays(1);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Flashcard card = (Flashcard) o;
        return question.equals(card.question) && answer.equals(card.answer);
    }

    @Override
    public int hashCode() {
        return Objects.hash(question, answer);
    }

    @Override
    public int compareTo(Flashcard other) {
        return this.nextReviewDate.compareTo(other.nextReviewDate);
    }
}