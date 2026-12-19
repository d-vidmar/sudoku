package com.example.sudoku;

import android.graphics.Color;
import android.media.MediaCodec;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.InputStreamReader;

public class MainActivity extends AppCompatActivity {

    static int izbranoSt = 1;
    static int[][] sudoku = new int[9][9];
    static int[][] sudokuResitev = new int[9][9];
    static int[][] uporabnikovVnos = new int[9][9];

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

        Button checkBtn = findViewById(R.id.check);
        checkBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast toast;
                if(jePravilno(uporabnikovVnos,sudokuResitev)) {
                    toast = Toast.makeText(MainActivity.this, "Pravilno!", Toast.LENGTH_SHORT);
                    toast.show();
                }
                else{
                    toast = Toast.makeText(MainActivity.this, "Narobe!", Toast.LENGTH_SHORT);
                    toast.show();
                }
            }
        });

        //polnjenje sudokuja
        TableLayout tl = findViewById(R.id.tableLayout);
        sudoku = vrniSudoku("sudoku1.txt");
        sudokuResitev = vrniSudoku("sudoku1R.txt");
        uporabnikovVnos = vrniSudoku("sudoku1.txt");
        for(int i=0; i<tl.getChildCount(); i++){
            TableRow tr = (TableRow) tl.getChildAt(i);
            for(int j=0; j<tr.getChildCount(); j++){
                TextView tv = (TextView) tr.getChildAt(j);
                if(sudoku[i][j]!=0){ //zacetna stevila
                    tv.setText(""+sudoku[i][j]);
                    tv.setTextColor(Color.BLACK);
                    continue;
                }
                tv.setText(""); //stevila, ki jih vnasa uporabnik
                tv.setTextColor(Color.rgb(160,160,160));
                tv.setClickable(true);
                int finalI = i;
                int finalJ = j;
                tv.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View v) {
                        tv.setText(""+izbranoSt);
                        uporabnikovVnos[finalI][finalJ]=izbranoSt;
                    }
                });
            }
        }

        //Stevila od 0 do 9
        LinearLayout izborSt = findViewById(R.id.izborStevil);
        for(int i=0; i<izborSt.getChildCount(); i++){
            TextView textSt = (TextView) izborSt.getChildAt(i);
            textSt.setBackgroundColor(Color.TRANSPARENT);
            textSt.setClickable(true);
            textSt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    TextView prejsneIzbranoSt = (TextView) izborSt.getChildAt(izbranoSt-1);
                    prejsneIzbranoSt.setBackgroundColor(Color.TRANSPARENT);
                    izbranoSt = Integer.parseInt(textSt.getText().toString());
                    textSt.setBackgroundColor(Color.WHITE);
                }
            });
        }

    }

    public int[][] vrniSudoku(String dat){
        int[][] t = new int[9][9];
        try{
            BufferedReader br = new BufferedReader(new InputStreamReader(getAssets().open(dat)));
            int i=0;
            while(br.ready()){
                String[] v = br.readLine().split(",");
                for(int j=0; j<v.length; j++){
                    t[i][j]=Integer.parseInt(v[j]);
                }
                i++;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return t;
        }
        return t;
    }

    public static boolean jePravilno(int[][] t1, int[][] t2){
        for(int i=0; i<t1.length; i++){
            for(int j=0; j<t1[i].length; j++){
                if(t1[i][j]!=t2[i][j])
                    return false;
            }
        }
        return true;
    }

}