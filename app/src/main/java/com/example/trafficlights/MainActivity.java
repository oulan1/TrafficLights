package com.example.trafficlights;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private static final long TIMER_DURATION_MS = 60000;
    private static final long TIMER_INTERVAL_MS = 1000;

    private ConstraintLayout myConstraintLayout;
    private TextView myTextView;
    private TextView timerTextView;
    private Button redButton;
    private Button yellowButton;
    private Button greenButton;
    private Button autoButton;

    private CountDownTimer countDownTimer;
    private boolean isAutoMode = false;
    private int currentStep = 0;

    private final int[] stepColors = {
            R.color.redColor,
            R.color.yellowColor,
            R.color.greenColor
    };

    private final int[] stepStrings = {
            R.string.red,
            R.string.yellow,
            R.string.green
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myConstraintLayout = findViewById(R.id.root_layout);
        myTextView = findViewById(R.id.textView);
        timerTextView = findViewById(R.id.textView_timer);
        redButton = findViewById(R.id.button_red);
        yellowButton = findViewById(R.id.button_yellow);
        greenButton = findViewById(R.id.button_green);
        autoButton = findViewById(R.id.button_auto);

        yellowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                myTextView.setText(R.string.yellow);
                myConstraintLayout.setBackgroundColor(
                        ContextCompat.getColor(MainActivity.this, R.color.yellowColor)
                );
            }
        });

        autoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isAutoMode) {
                    stopAutoMode();
                } else {
                    startAutoMode();
                }
            }
        });
    }

    public void onRedButtonClick(View view) {
        myTextView.setText(R.string.red);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.redColor));
    }

    public void onGreenButtonClick(View view) {
        myTextView.setText(R.string.green);
        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.greenColor));
    }

    private void startAutoMode() {
        isAutoMode = true;
        autoButton.setText(R.string.stop);
        setManualButtonsEnabled(false);

        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.grayColor));

        currentStep = 0;
        applyAutoStep();
        startTimer();
    }

    private void stopAutoMode() {
        isAutoMode = false;
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }

        autoButton.setText(R.string.auto);
        timerTextView.setText(R.string.timer_default);
        setManualButtonsEnabled(true);

        int defaultBtnColor = ContextCompat.getColor(this, R.color.buttonDefaultColor);
        setManualButtonsColor(defaultBtnColor);

        myConstraintLayout.setBackgroundColor(ContextCompat.getColor(this, R.color.redColor));
        myTextView.setText(R.string.red);
    }

    private void startTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        countDownTimer = new CountDownTimer(TIMER_DURATION_MS, TIMER_INTERVAL_MS) {
            @Override
            public void onTick(long millisUntilFinished) {
                long secondsLeft = millisUntilFinished / 1000;
                long minutes = secondsLeft / 60;
                long seconds = secondsLeft % 60;
                timerTextView.setText(getString(R.string.timer_format, minutes, seconds));
            }

            @Override
            public void onFinish() {
                if (!isAutoMode) return;
                currentStep = (currentStep + 1) % stepColors.length;
                applyAutoStep();
                startTimer();
            }
        }.start();
    }

    private void applyAutoStep() {
        int color = ContextCompat.getColor(this, stepColors[currentStep]);
        setManualButtonsColor(color);
        myTextView.setText(stepStrings[currentStep]);
    }

    private void setManualButtonsEnabled(boolean enabled) {
        redButton.setEnabled(enabled);
        yellowButton.setEnabled(enabled);
        greenButton.setEnabled(enabled);
    }

    private void setManualButtonsColor(int color) {
        ColorStateList tint = ColorStateList.valueOf(color);
        redButton.setBackgroundTintList(tint);
        yellowButton.setBackgroundTintList(tint);
        greenButton.setBackgroundTintList(tint);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}