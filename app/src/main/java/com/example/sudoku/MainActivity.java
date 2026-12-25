package com.example.sudoku;

import static android.view.View.INVISIBLE;
import static android.view.View.VISIBLE;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    static int izbranoSt = 1;
    static int[][] sudoku = new int[9][9];
    static int[][] sudokuResitev = new int[9][9];
    static int[][] uporabnikovVnos = new int[9][9];

    static boolean paused = false;
    static int solvingTime = 0;
    Timer timer;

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

        //timer
        solvingTime=0;
        paused=false;
        TextView textTimer = findViewById(R.id.timerText);
        timer = new Timer();
        TimerTask timertask = new TimerTask() {
            @Override
            public void run() {
                MainActivity.this.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        solvingTime++;
                        int s=solvingTime%60;
                        int m=solvingTime/60;
                        if(m>0)
                            textTimer.setText(m+"min "+s+"s");
                        else
                            textTimer.setText(s+"s");
                    }
                });
            }
        };
        timer.schedule(timertask,1000,1000);


        //pause menu
        ImageButton pauseBtn = findViewById(R.id.pauseButton);
        ImageButton resumeBtn = findViewById(R.id.resumeButton);
        ImageButton homeBtn = findViewById(R.id.homeButton);
        ConstraintLayout pauseMenu = findViewById(R.id.pauseMenu);
        pauseMenu.setVisibility(INVISIBLE);
        pauseBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                timer.cancel();
                pauseMenu.setVisibility(VISIBLE);
                paused=true;
            }
        });
        resumeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                pauseMenu.setVisibility(INVISIBLE);
                //resume timer
                timer = new Timer();
                TimerTask task = new TimerTask() {
                    @Override
                    public void run() {
                        MainActivity.this.runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                solvingTime++;
                                int s=solvingTime%60;
                                int m=solvingTime/60;
                                if(m>0)
                                    textTimer.setText(m+"min "+s+"s");
                                else
                                    textTimer.setText(s+"s");
                            }
                        });
                    }
                };
                timer.schedule(task,0,1000);
                paused=false;
            }
        });
        homeBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToStart();
            }
        });


        //polnjenje sudokuja
        String datoteka = "easy/sudoku1.txt";
        String datotekaResitev = "easy/sudoku1R.txt";
        TableLayout tl = findViewById(R.id.tableLayout);
        sudoku = vrniSudoku(datoteka);
        sudokuResitev = vrniSudoku(datotekaResitev);
        uporabnikovVnos = vrniSudoku(datoteka);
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
                        if(paused) //ne naredi nic
                            return;
                        tv.setText(""+izbranoSt);
                        uporabnikovVnos[finalI][finalJ]=izbranoSt;
                        if(jePravilno(uporabnikovVnos,sudokuResitev)) {
                            goToResults();
                            timer.cancel();
                        }
                    }
                });
            }
        }

        //Stevila od 0 do 9
        LinearLayout izborSt = findViewById(R.id.izborStevil);
        for(int i=0; i<izborSt.getChildCount(); i++){
            TextView textSt = (TextView) izborSt.getChildAt(i);
            textSt.setClickable(true);
            textSt.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if(paused) //ne naredi nic
                        return;
                    TextView prejsneIzbranoSt = (TextView) izborSt.getChildAt(izbranoSt - 1);
                    prejsneIzbranoSt.setBackgroundColor(Color.TRANSPARENT);
                    prejsneIzbranoSt.setTextColor(Color.BLACK);
                    izbranoSt = Integer.parseInt(textSt.getText().toString());
                    textSt.setBackgroundColor(Color.rgb(60,80,180));
                    textSt.setTextColor(Color.WHITE);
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

    public void goToResults(){
        Intent intent = new Intent(this, ResultsActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        intent.putExtra("solvingtime",solvingTime);
        startActivity(intent);
    }

    public void goToStart(){
        Intent intent = new Intent(this, Start.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
    }

}