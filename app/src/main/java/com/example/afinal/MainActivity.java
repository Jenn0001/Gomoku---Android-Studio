package com.example.afinal;

import android.content.Context;
import android.content.DialogInterface;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Context gthis;
    boolean isblack = false;

    int[][] mesh = new int[40][40];

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gthis = this;

        FrameLayout fl1 = (FrameLayout) findViewById(R.id.fl1);
        makeline line = new makeline();
        fl1.addView(line);

        frame_touch fc = new frame_touch();
        fl1.setOnTouchListener(fc);

        Button bt1 = (Button) findViewById(R.id.bt1);
        buttonclick btc = new buttonclick();
        bt1.setOnClickListener(btc);

    }

    class buttonclick implements View.OnClickListener{
        @Override
        public void onClick(View v) {
            changetheme();
        }
    }

    public void changetheme() {

        LayoutInflater inflater = LayoutInflater.from(this);
        View view2 = inflater.inflate(R.layout.activity_main2, null);
        RadioGroup rg1 = view2.findViewById(R.id.rg1);

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Change theme");
        builder.setView( view2 );

        positive_bt posbt = new positive_bt(rg1);
        builder.setPositiveButton("change", posbt);

        builder.show();
    }

    class positive_bt implements DialogInterface.OnClickListener {

        RadioGroup rg1;
        positive_bt(RadioGroup rg1){
            this.rg1 = rg1;
        }

        @Override
        public void onClick(DialogInterface inf, int i){
            FrameLayout fl1 = (FrameLayout) findViewById(R.id.fl1);
            int checkradioid = rg1.getCheckedRadioButtonId();
            if(checkradioid == R.id.yellow) {
                fl1.setBackgroundColor(Color.YELLOW);
            }
            if(checkradioid == R.id.red) {
                fl1.setBackgroundColor(Color.RED);
            }
        }
    }


    boolean gameOver = false;
    class frame_touch implements View.OnTouchListener {
        @Override
        public boolean onTouch(View v, MotionEvent ev) {
            if (gameOver) return true; // Prevent playing after someone wins

            if (ev.getAction() == MotionEvent.ACTION_DOWN) {
                FrameLayout frame = findViewById(R.id.fl1);
                TextView tv1 = findViewById(R.id.tv1);

                int indx = (int) Math.round(ev.getX() * 0.01);
                int indy = (int) Math.round(ev.getY() * 0.01);

                tv1.setText("Last move: Column " + indx + ", Row " + indy);

                if (mesh[indx][indy] == 0) {
                    int color = isblack ? 1 : 2;
                    mesh[indx][indy] = color;

                    ball newBall = new ball(color);
                    frame.addView(newBall);
                    newBall.setX(Math.round(ev.getX() * 0.01) * 100 - 50f);
                    newBall.setY(Math.round(ev.getY() * 0.01) * 100 - 50f);

                    if (checkWin(indx, indy, color)) {
                        String winner = (color == 1) ? "Black" : "White";
                        gameOver = true; // stop further moves

                        new AlertDialog.Builder(gthis)
                                .setTitle("Game Over")
                                .setMessage(winner + " wins! Play again?")
                                .setPositiveButton("Restart", (dialog, which) -> restartGame())
                                .setNegativeButton("Exit", (dialog, which) -> finish())
                                .show();
                    }

                    isblack = !isblack;
                }
            }
            return true;
        }
    }


    class ball extends View {
        int color; // 1 = black, 2 = white

        ball(int color) {
            super(gthis);
            this.color = color;
        }

        @Override
        public void onDraw(Canvas cv) {
            Paint pt = new Paint();
            pt.setColor(color == 1 ? Color.BLACK : Color.WHITE);
            cv.drawCircle(50, 50, 50, pt);
        }
    }

    class makeline extends View {
        makeline() {
            super(gthis);
        }
        public void onDraw(Canvas cv) {
            Paint pt = new Paint();
            pt.setColor(Color.BLACK);
            pt.setStrokeWidth(5f);

            for(int i=0; i<40; i++){
                // vertical line
                cv.drawLine(i*100,0,i*100,cv.getHeight(), pt);
                // horizontal line
                cv.drawLine(0,i*100,cv.getWidth(), i*100, pt);
            }

        }
    }
    //checks if placing a circle at position with given color, 1 = black, 2 = white
// results in 5 circles in a row in any direction: horizontal, vertical, or diagonal.
    public boolean checkWin(int x, int y, int color) {
        // Define the directions to check:
        int[][] directions = {
                {1, 0},  // horizontal
                {0, 1},  // vertical
                {1, 1},  // diagonal
                {1, -1}  // anti-diagonal
        };

        // Loop over each direction
        for (int[] dir : directions) {
            int count = 1; // Start with the placed circle
            int dx = dir[0], dy = dir[1];

            // Check in the positive direction of the line
            for (int i = 1; i < 5; i++) {
                int nx = x + dx * i;
                int ny = y + dy * i;

                // Check boundaries and if the same color circle exists
                if (nx >= 0 && ny >= 0 && nx < 40 && ny < 40 && mesh[nx][ny] == color) {
                    count++;
                } else {
                    break; // stop if out of bounds or color doesn't match
                }
            }

            // Check in the negative direction of the line
            for (int i = 1; i < 5; i++) {
                int nx = x - dx * i;
                int ny = y - dy * i;

                if (nx >= 0 && ny >= 0 && nx < 40 && ny < 40 && mesh[nx][ny] == color) {
                    count++;
                } else {
                    break;
                }
            }

            // If total count in both directions (plus current) is 5 or more, the player wins
            if (count >= 5) return true;
        }

        // No 5 in-a-row found
        return false;
    }

    public void restartGame() {
        // Clear the mesh
        for (int i = 0; i < 40; i++) {
            for (int j = 0; j < 40; j++) {
                mesh[i][j] = 0;
            }
        }

        // Remove all balls from the frame
        FrameLayout fl1 = findViewById(R.id.fl1);
        fl1.removeAllViews();

        // Redraw the grid
        makeline line = new makeline();
        fl1.addView(line);

        // Reset flags
        isblack = false;
        gameOver = false;

        // Reset coordinate label
        TextView tv1 = findViewById(R.id.tv1);
        tv1.setText("Last move: none");
    }
}