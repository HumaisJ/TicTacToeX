package com.my.tictactoex;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Button btn1p, btn2p;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btn1p = findViewById(R.id.button);
        btn2p = findViewById(R.id.button2);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn1p.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v)
            {
                MediaPlayer mp = MediaPlayer.create(MainActivity.this, R.raw.onoff);
                mp.start();

                Intent i = new Intent(MainActivity.this, SinglePlayer.class);
                startActivity(i);
            }
        });

        btn2p.setOnClickListener(new View.OnClickListener(){
            @Override
            public void onClick(View v)
            {
                MediaPlayer mp = MediaPlayer.create(MainActivity.this, R.raw.onoff);
                mp.start();

                Intent i = new Intent(MainActivity.this, DoublePlayer.class);
                startActivity(i);
            }
        });

    }

    public void playSound(View view) {
        MediaPlayer mp = MediaPlayer.create(this, R.raw.moderntech);
        mp.start();

        mp.setOnCompletionListener(mediaPlayer -> {
            mediaPlayer.release();
        });
    }
}