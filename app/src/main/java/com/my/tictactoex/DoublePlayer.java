package com.my.tictactoex;

import android.content.DialogInterface;
import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class DoublePlayer extends AppCompatActivity {

    private TextView textView;
    private final int[] BUTTON_IDS = {
            R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
    };
    private String[] gameRecord = {"1", "2", "3", "4", "5", "6", "7", "8", "9"};
    private int player = 0;
    private int playerTurnCheck = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_linear);

        textView = findViewById(R.id.textView2);

        for (int i = 0; i < BUTTON_IDS.length; i++) {
            Button button = findViewById(BUTTON_IDS[i]);
            if (button != null) {
                button.setTag(i);
                button.setOnClickListener(this::onButtonClick);
            }
        }

    }

    //logic for sound
    public void playSound(View view) {
        MediaPlayer mp = MediaPlayer.create(this, R.raw.moderntech);
        mp.start();

        mp.setOnCompletionListener(mediaPlayer -> {
            mediaPlayer.release();
        });
    }

    private void onButtonClick(View view) {

        MediaPlayer mp = MediaPlayer.create(this, R.raw.moderntech);
        mp.start();

        mp.setOnCompletionListener(mediaPlayer -> {
            mediaPlayer.release();
        });

        Button button = (Button) view;

        String result = displayDouble(button);
        if(!result.equals(""))
        {
            return;
        }
    }


    public String displayDouble(Button button) {
        String buttonText = button.getText().toString();
        String playerSymbol = "";

        if (playerTurnCheck % 2 == 0) {
            playerSymbol = "X";

        } else {
            playerSymbol = "O";

        }

        if (!buttonText.equals("X") && !buttonText.equals("O")) {
            int buttonIndex = (int) button.getTag();
            gameRecord[buttonIndex] = playerSymbol;

            button.setText(playerSymbol);
            button.setEnabled(false);
            int win = checkWin(playerSymbol);
            if (win == 1) {
                textView.setText("Player X WINS!");
                for (int id : BUTTON_IDS) {
                    Button btnext = findViewById(id);
                    if (btnext != null) { // Ensure button is found to prevent NullPointer
                        btnext.setEnabled(false);
                    }
                    showAlertDialog("Player X WINS!");
                }
                return "Player X WINS!";

            } else if (win == 2) {
                textView.setText("Player O WINS!");
                for (int id : BUTTON_IDS) {
                    Button btnext = findViewById(id);
                    if (button != null) { // Ensure button is found to prevent NullPointer
                        button.setEnabled(false);
                    }
                }
                showAlertDialog("Player O WINS!");
                return "Player O WINS!";
            } else {
                if(playerTurnCheck==8)
                {
                    showAlertDialog("IT IS A DRAW!");
                    return "IT IS A DRAW!";
                }
                else if((playerTurnCheck+1)%2==0)
                {
                    textView.setText("Player X's turn");
                }
                else
                {
                    textView.setText("Player O's turn");
                }
            }
        }

        playerTurnCheck++;
        return "";
    }
    public int checkWin(String player) {
        if ((gameRecord[0].equals(player) && gameRecord[1].equals(player) && gameRecord[2].equals(player)) ||
                (gameRecord[3].equals(player) && gameRecord[4].equals(player) && gameRecord[5].equals(player)) ||
                (gameRecord[6].equals(player) && gameRecord[7].equals(player) && gameRecord[8].equals(player)) ||
                (gameRecord[0].equals(player) && gameRecord[3].equals(player) && gameRecord[6].equals(player)) ||
                (gameRecord[1].equals(player) && gameRecord[4].equals(player) && gameRecord[7].equals(player)) ||
                (gameRecord[2].equals(player) && gameRecord[5].equals(player) && gameRecord[8].equals(player)) ||
                (gameRecord[0].equals(player) && gameRecord[4].equals(player) && gameRecord[8].equals(player)) ||
                (gameRecord[2].equals(player) && gameRecord[4].equals(player) && gameRecord[6].equals(player))) {
            return player.equals("X") ? 1 : 2;
        }
        return 0;
    }

    private void showAlertDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Winner Announcement") //
                .setMessage(message) //
                .setCancelable(false) // Prevents closing the dialog by tapping outside
                .setPositiveButton("Play Again", (dialog, id) -> {
                        dialog.dismiss();
                        recreate();
                })
                .setNegativeButton("Exit", (dialog, id)-> finish());
        builder.create().show();
        MediaPlayer mp = MediaPlayer.create(this, R.raw.negativetone);
        mp.start();

        mp.setOnCompletionListener(mediaPlayer -> {
            mediaPlayer.release();
        });
    }
}