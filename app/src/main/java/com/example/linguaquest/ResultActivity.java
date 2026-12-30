package com.example.linguaquest;

import android.animation.ValueAnimator;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.util.ArrayList;

public class ResultActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_result);

        // 1. Start Animated Gradient Banner
        LinearLayout resultBanner = findViewById(R.id.resultBanner);
        if (resultBanner.getBackground() instanceof AnimationDrawable) {
            AnimationDrawable anim = (AnimationDrawable) resultBanner.getBackground();
            anim.setEnterFadeDuration(1500);
            anim.setExitFadeDuration(1500);
            anim.start();
        }

        TextView tvBadge = findViewById(R.id.tvBadge);
        TextView tvPercentageBig = findViewById(R.id.tvPercentageBig);
        TextView tvScoreSummary = findViewById(R.id.tvScoreSummary);
        LinearLayout llFeedbackContainer = findViewById(R.id.llFeedbackContainer);
        ProgressBar progressBarAi = findViewById(R.id.progressBarAi);
        Button btnRestart = findViewById(R.id.btnRestart);

        int score = getIntent().getIntExtra("SCORE", 0);
        int total = getIntent().getIntExtra("TOTAL", 10);
        ArrayList<Question> wrongList = (ArrayList<Question>) getIntent().getSerializableExtra("WRONG_LIST");

        int percentage = (total > 0) ? (score * 100) / total : 0;
        tvScoreSummary.setText("Correct: " + score + "  |  Wrong: " + (total - score));

        // 2. Dynamic Performance Badge
        if (percentage >= 80) {
            tvBadge.setText("🏆 Vocabulary Master!");
        } else if (percentage >= 50) {
            tvBadge.setText("🌟 Great Effort!");
        } else {
            tvBadge.setText("📚 Keep Practicing!");
        }

        // 3. Smooth Counting Animation for Percentage (0% -> target %)
        ValueAnimator animator = ValueAnimator.ofInt(0, percentage);
        animator.setDuration(1200);
        animator.addUpdateListener(animation ->
                tvPercentageBig.setText(animation.getAnimatedValue().toString() + "%")
        );
        animator.start();

        // 4. Staggered Card Pop-In Animation for AI Coach Feedback
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            progressBarAi.setVisibility(View.GONE);

            if (wrongList == null || wrongList.isEmpty()) {
                addAnimatedCard(llFeedbackContainer,
                        "<font color='#047857' size='5'><b>🎉 Flawless Victory! (10/10)</b></font><br><br>" +
                                "You mastered every single word in this quiz!", 0);
            } else {
                for (int i = 0; i < wrongList.size(); i++) {
                    Question q = wrongList.get(i);
                    String cardHtml =
                            "<font color='#1E3A8A' size='5'><b>" + (i + 1) + ". " + q.word + "</b></font><br><br>" +
                                    "<b>Meaning:</b> " + q.meaning + "<br>" +
                                    "<b>Example:</b> <i>\"" + q.example + "\"</i><br>" +
                                    "<font color='#047857'><b>💡 Study Tip:</b> " + q.tip + "</font>";
                    addAnimatedCard(llFeedbackContainer, cardHtml, i * 140L);
                }
            }
        }, 900);

        btnRestart.setOnClickListener(v -> {
            startActivity(new Intent(this, QuizActivity.class));
            finish();
        });
    }

    private void addAnimatedCard(LinearLayout container, String htmlContent, long delayMs) {
        TextView card = new TextView(this);
        card.setText(Html.fromHtml(htmlContent, Html.FROM_HTML_MODE_LEGACY));
        card.setTextSize(15f);
        card.setTextColor(Color.parseColor("#1E293B"));
        card.setBackground(ContextCompat.getDrawable(this, R.drawable.bg_pro_card));
        card.setPadding(48, 40, 48, 40);
        card.setElevation(6f);
        card.setLineSpacing(6f, 1.0f);

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, 28);
        card.setLayoutParams(params);

        // Initial invisible & shifted state
        card.setAlpha(0f);
        card.setTranslationY(60f);
        container.addView(card);

        // Animate smoothly into view one by one
        card.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(delayMs)
                .setDuration(450)
                .start();
    }
}
