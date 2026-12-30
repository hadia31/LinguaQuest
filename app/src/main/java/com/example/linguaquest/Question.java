package com.example.linguaquest;

import java.io.Serializable;
import java.util.List;

public class Question implements Serializable {
    public String word, meaning, example, tip;
    public List<String> options;
    public int correctIndex;

    public Question(String word, List<String> options, int correctIndex, String meaning, String example, String tip) {
        this.word = word;
        this.options = options;
        this.correctIndex = correctIndex;
        this.meaning = meaning;
        this.example = example;
        this.tip = tip;
    }
}
