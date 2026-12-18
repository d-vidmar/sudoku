package com.example.sudoku;

import android.graphics.Color;
import android.media.MediaCodec;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    static int izbranoSt = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TableLayout tl = findViewById(R.id.tableLayout);
        for(int i=0; i<tl.getChildCount(); i++){
            TableRow tr = (TableRow) tl.getChildAt(i);
            for(int j=0; j<tr.getChildCount(); j++){
                TextView tv = (TextView) tr.getChildAt(j);
                tv.setText(" ");
                tv.setClickable(true);
                tv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        tv.setText(""+izbranoSt);
                    }
                });
            }
        }

        LinearLayout izborSt = findViewById(R.id.izborStevil);
        for(int i=0; i<izborSt.getChildCount(); i++){
            TextView textSt = (TextView) izborSt.getChildAt(i);
            textSt.setBackgroundColor(Color.WHITE);
            textSt.setClickable(true);
            textSt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TextView prejsneIzbranoSt = (TextView) izborSt.getChildAt(izbranoSt-1);
                    prejsneIzbranoSt.setBackgroundColor(Color.WHITE);
                    izbranoSt = Integer.parseInt(textSt.getText().toString());
                    textSt.setBackgroundColor(Color.CYAN);
                }
            });
        }



    }
}