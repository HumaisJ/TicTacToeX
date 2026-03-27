package com.my.tictactoex;

import android.content.DialogInterface;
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

import java.util.Random;

public class SinglePlayer extends AppCompatActivity {
    private TextView textView;
    private static final int[] BUTTON_IDS = {
            R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
    };
    // Removed static so state resets each time activity is created
    private String[] gameRecord = {"1", "2", "3", "4", "5", "6", "7", "8", "9"};
    private int playerTurnCheck = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_linear);

        textView = findViewById(R.id.textView2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.linear), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        for (int i = 0; i < BUTTON_IDS.length; i++) {
            Button button = findViewById(BUTTON_IDS[i]);
            if (button != null) {
                button.setTag(i);  // THIS was missing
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
        String result = handlePlayerTurn(button);
        if (!result.equals("")) {
            return;
        }
    }

    public String handlePlayerTurn(Button button) {
        String buttonText = button.getText().toString();

        // Ignore clicks on already-played cells
        if (buttonText.equals("X") || buttonText.equals("O")) {
            return "occupied";
        }

        // Use the tag set on each button to get its 0-based index
        int buttonIndex = (int) button.getTag();

        // --- Player X's turn ---
        gameRecord[buttonIndex] = "X";
        button.setText("X");
        button.setEnabled(false);
        playerTurnCheck++;

        int win = checkWin("X");
        if (win == 1) {
            textView.setText("Player X WINS!");
            disableAllButtons();
            showAlertDialog("Player X WINS!");
            return "Player X WINS!";
        }
        if (playerTurnCheck == 9) {
            showAlertDialog("IT IS A DRAW!");
            return "IT IS A DRAW!";
        }

        textView.setText("Computer is thinking...");

        // --- Computer (O) turn ---
        int btnIndex = comTurn(); // returns 0-based index

        gameRecord[btnIndex] = "O";
        Button compButton = findViewById(BUTTON_IDS[btnIndex]);
        compButton.setText("O");
        compButton.setEnabled(false);
        playerTurnCheck++;

        win = checkWin("O");
        if (win == 2) {
            textView.setText("Computer WINS!");
            disableAllButtons();
            showAlertDialog("Computer WINS!");
            return "Computer WINS!";
        }
        if (playerTurnCheck == 9) {
            showAlertDialog("IT IS A DRAW!");
            return "IT IS A DRAW!";
        }

        textView.setText("Your turn (X)");
        return "";
    }

    private void disableAllButtons() {
        for (int id : BUTTON_IDS) {
            Button btn = findViewById(id);
            if (btn != null) btn.setEnabled(false);
        }
    }

    public int checkWin(String player) {
        // Using .equals() for correct string comparison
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

    // Returns a 0-based index for the computer's chosen cell
    public int comTurn() {
        // Try to win or block — all indices are 0-based
        int[][] lines = {
                {0,1,2},{3,4,5},{6,7,8}, // rows
                {0,3,6},{1,4,7},{2,5,8}, // columns
                {0,4,8},{2,4,6}          // diagonals
        };

        // First pass: try to win
        for (int[] line : lines) {
            int result = findBestMove(line, "O");
            if (result != -1) return result;
        }

        // Second pass: block player X
        for (int[] line : lines) {
            int result = findBestMove(line, "X");
            if (result != -1) return result;
        }

        // Take center if available
        if (!gameRecord[4].equals("X") && !gameRecord[4].equals("O")) return 4;

        // Take a corner
        int[] corners = {0, 2, 6, 8};
        for (int c : corners) {
            if (!gameRecord[c].equals("X") && !gameRecord[c].equals("O")) return c;
        }

        // Take any available cell
        for (int i = 0; i < 9; i++) {
            if (!gameRecord[i].equals("X") && !gameRecord[i].equals("O")) return i;
        }

        return 0; // fallback (board full, shouldn't reach here)
    }

    // If two cells in a line match the target and the third is empty, return the empty index
    private int findBestMove(int[] line, String target) {
        int emptyCount = 0, emptyIndex = -1, matchCount = 0;
        for (int idx : line) {
            if (!gameRecord[idx].equals("X") && !gameRecord[idx].equals("O")) {
                emptyCount++;
                emptyIndex = idx;
            } else if (gameRecord[idx].equals(target)) {
                matchCount++;
            }
        }
        if (matchCount == 2 && emptyCount == 1) return emptyIndex;
        return -1;
    }

    private void showAlertDialog(String message) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Game Over")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("Play Again", (dialog, id) -> {
                    dialog.dismiss();
                    recreate(); // Restart the activity cleanly
                })
                .setNegativeButton("Exit", (dialog, id) -> finish());
        builder.create().show();
        MediaPlayer mp = MediaPlayer.create(this, R.raw.negativetone);
        mp.start();

        mp.setOnCompletionListener(mediaPlayer -> {
            mediaPlayer.release();
        });
    }
}