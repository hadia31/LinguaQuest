package com.example.linguaquest;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.mlkit.common.model.DownloadConditions;
import com.google.mlkit.nl.translate.*;
import java.util.ArrayList;
import java.util.List;

public class QuizActivity extends AppCompatActivity {

    private TextView tvProgress, tvStreak, tvWord, tvUrduTranslation;
    private ProgressBar quizProgressBar;
    private LinearLayout quizCard;
    private RadioGroup rgOptions;
    private RadioButton rb1, rb2, rb3, rb4;
    private List<Question> questions;
    private final ArrayList<Question> wrongQuestions = new ArrayList<>();
    private int currentIndex = 0, score = 0, streak = 0;
    private Translator translator;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        tvProgress = findViewById(R.id.tvProgress);
        tvStreak = findViewById(R.id.tvStreak);
        quizProgressBar = findViewById(R.id.quizProgressBar);
        quizCard = findViewById(R.id.quizCard);
        tvWord = findViewById(R.id.tvWord);
        tvUrduTranslation = findViewById(R.id.tvUrduTranslation);
        rgOptions = findViewById(R.id.rgOptions);
        rb1 = findViewById(R.id.rbOption1);
        rb2 = findViewById(R.id.rbOption2);
        rb3 = findViewById(R.id.rbOption3);
        rb4 = findViewById(R.id.rbOption4);
        Button btnTranslate = findViewById(R.id.btnTranslate);
        Button btnNext = findViewById(R.id.btnNext);

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        questions = dbHelper.getRandom10Questions();

        TranslatorOptions options = new TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.URDU)
                .build();
        translator = Translation.getClient(options);
        translator.downloadModelIfNeeded(new DownloadConditions.Builder().build());

        displayQuestion();

        btnTranslate.setOnClickListener(v -> {
            String currentWord = questions.get(currentIndex).word;
            tvUrduTranslation.setText("Translating...");
            translator.translate(currentWord)
                    .addOnSuccessListener(urdu -> tvUrduTranslation.setText("Urdu: " + urdu))
                    .addOnFailureListener(e -> tvUrduTranslation.setText("Meaning: " + questions.get(currentIndex).meaning));
        });

        btnNext.setOnClickListener(v -> {
            int selectedId = rgOptions.getCheckedRadioButtonId();
            if (selectedId == -1) {
                Toast.makeText(this, "Please select an option", Toast.LENGTH_SHORT).show();
                return;
            }
            int selectedIdx = (selectedId == R.id.rbOption1) ? 0 : (selectedId == R.id.rbOption2) ? 1 : (selectedId == R.id.rbOption3) ? 2 : 3;
            Question q = questions.get(currentIndex);

            if (selectedIdx == q.correctIndex) {
                score++;
                streak++;
                Toast.makeText(this, "Correct! 🎉", Toast.LENGTH_SHORT).show();
            } else {
                streak = 0;
                wrongQuestions.add(q);
                Toast.makeText(this, "Wrong! Correct was: " + q.options.get(q.correctIndex), Toast.LENGTH_SHORT).show();
            }

            currentIndex++;
            if (currentIndex < questions.size()) {
                displayQuestion();
            } else {
                Intent intent = new Intent(this, ResultActivity.class);
                intent.putExtra("SCORE", score);
                intent.putExtra("TOTAL", questions.size());
                intent.putExtra("WRONG_LIST", wrongQuestions);
                startActivity(intent);
                finish();
            }
        });
    }

    private void displayQuestion() {
        rgOptions.clearCheck();
        tvUrduTranslation.setText("");
        Question q = questions.get(currentIndex);

        tvProgress.setText("Question " + (currentIndex + 1) + " / " + questions.size());
        tvStreak.setText("Streak: " + streak + " 🔥");
        quizProgressBar.setProgress(currentIndex + 1);
        tvWord.setText(q.word);

        rb1.setText(q.options.get(0));
        rb2.setText(q.options.get(1));
        rb3.setText(q.options.get(2));
        rb4.setText(q.options.get(3));

        // Smooth card animation on every new question
        quizCard.setAlpha(0.3f);
        quizCard.setTranslationX(60f);
        quizCard.animate().alpha(1f).translationX(0f).setDuration(350).start();
    }
}
