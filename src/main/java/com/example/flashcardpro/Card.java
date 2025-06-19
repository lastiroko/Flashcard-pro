package com.example.flashcardpro;
public abstract class Card {
    protected String question;
    protected String answer;

    public Card(String question, String answer) {
        this.question = question;
        this.answer = answer;
    }

    public  String getQuestion() {
        return question;
    }
    public String getAnswer() {
        return answer;
    }

    public abstract void markCorrect();
    public abstract void markIncorrect();

}
