package com.example.mazegame;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private MazeView mazeView;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable repeatMove;
    private boolean isHolding = false;

    // швидкість руху при утриманні
    private static final int REPEAT_DELAY_MS = 70;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        mazeView = findViewById(R.id.mazeView);

        Button btnUp = findViewById(R.id.btnUp);
        Button btnDown = findViewById(R.id.btnDown);
        Button btnLeft = findViewById(R.id.btnLeft);
        Button btnRight = findViewById(R.id.btnRight);
        Button btnReset = findViewById(R.id.btnReset);

        setHoldMove(btnUp, 0, -1);
        setHoldMove(btnDown, 0, 1);
        setHoldMove(btnLeft, -1, 0);
        setHoldMove(btnRight, 1, 0);

        btnReset.setOnClickListener(v -> mazeView.resetAndGenerate());
    }

    private void setHoldMove(View button, int dx, int dy) {
        button.setOnTouchListener((v, event) -> {
            switch (event.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    isHolding = true;
                    mazeView.move(dx, dy);
                    repeatMove = new Runnable() {
                        @Override
                        public void run() {
                            if (!isHolding) return;
                            mazeView.move(dx, dy);
                            handler.postDelayed(this, REPEAT_DELAY_MS);
                        }
                    };
                    handler.postDelayed(repeatMove, REPEAT_DELAY_MS);
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    isHolding = false;
                    handler.removeCallbacksAndMessages(null);
                    return true;
            }
            return false;
        });
    }
}


