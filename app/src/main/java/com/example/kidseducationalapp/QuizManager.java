package com.example.kidseducationalapp;

public class QuizManager {

    private int index = 0;

    private final String[][] questions = {
            {"Where are the eyes?", "eyes"},
            {"Where is the head?", "head"},
            {"Where are the hands?", "hands"}
    };

    public String getCurrentQuestion() {
        return questions[index][0];
    }

    public boolean isCorrect(String answer) {
        if (questions[index][1].equals(answer)) {
            index = (index + 1) % questions.length;
            return true;
        }
        return false;
    }
}
