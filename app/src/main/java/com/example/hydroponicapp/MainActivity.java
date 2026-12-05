package com.example.hydroponicapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Timer;
import java.util.TimerTask;

public class MainActivity extends AppCompatActivity {

    FirebaseDatabase fDatabase;
    DatabaseReference dRef;

    private TextView time1;
    private TextView time2;
    private TextView phVal;
    private TextView tdsVal;
    private TextView waterLevelVal;

    private SeekBar bar1;
    private SeekBar bar2;

    private ProgressBar phPb;
    private ProgressBar tdsPb;
    private ProgressBar waterLevelPb;

    int phCounter = 0;
    int tdsCounter = 0;
    int waterLevelCounter = 0;

    int counterM1 = 0;
    int counterS1 = 1;

    int counterM2 = 0;
    int counterS2 = 1;

    int point1 = 0;
    int point2 = 0;

    int a=0;
    int b=0;
    int c=0;

    int minutes; // set the number of minutes for the countdown
    int seconds; // set the number of seconds for the countdown

    int phValue;
    int tdsValue;
    int waterLevelValue;

    boolean countdown1;
    boolean countdown2;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.page4);

        fDatabase = FirebaseDatabase.getInstance();
        dRef = fDatabase.getReference("ESP32");

        phProgress();
        tdsProgress();
        waterLevelProgress();
        timer1();
        timer2();
    }
    public void exitButton(View v){System.exit(0);}

    public void timer1(){
        time1 = findViewById(R.id.timer1);
        bar1 = (SeekBar) findViewById(R.id.seekBar1);

        new CountDownTimer(1000, 1000) {
            public void onTick(long millisUntilFinished) {
                // Used for formatting digit to be in 2 digits only
                NumberFormat timer1 = new DecimalFormat("00");
                long hour = (millisUntilFinished / 3600000) % 24;
                long min = (millisUntilFinished / 60000) % 60;
                long sec = (millisUntilFinished / 1000) % 60;
                time1.setText(timer1.format(hour) + ":" + timer1.format(min) + ":" + timer1.format(sec));
                countdown1 = true;
                Log.i("counting",timer1.format(hour) + ":" + timer1.format(min) + ":" + timer1.format(sec));
            }
            // When the task is over it will print 00:00:00 there
            public void onFinish() {

                time1.setText("OFF");
                countdown1 = false;
            }
        }.start();
    }

    public void timer2(){
        time2 = findViewById(R.id.timer2);
        bar2 = (SeekBar) findViewById(R.id.seekBar2);
        new CountDownTimer(50000, 1000) {
            public void onTick(long millisUntilFinished) {
                // Used for formatting digit to be in 2 digits only
                NumberFormat timer2 = new DecimalFormat("00");
                long hour = (millisUntilFinished / 3600000) % 24;
                long min = (millisUntilFinished / 60000) % 60;
                long sec = (millisUntilFinished / 1000) % 60;
                time2.setText(timer2.format(hour) + ":" + timer2.format(min) + ":" + timer2.format(sec));
            }
            // When the task is over it will print 00:00:00 there
            public void onFinish() {
                time2.setText("00:00:00");
            }
        }.start();

    }

    public void phProgress(){
        phPb = (ProgressBar)findViewById(R.id.PHBar);
        phVal = (TextView) findViewById(R.id.phValue);
        dRef.child("Sensor").child("a").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    Log.i("firebase","PH value: " + snapshot.getValue(int.class));

                    phPb = (ProgressBar)findViewById(R.id.PHBar);
                    phPb.setProgress(phValue);
                    phVal.setText(""+phValue);
                    phValue = snapshot.getValue(int.class);


                }else{
                    tdsPb.setProgress(0);
                    Log.i("firebase", "PH not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
            }
        });

    }

    public void tdsProgress(){
        tdsPb = (ProgressBar)findViewById(R.id.TDSBar);
        tdsVal = (TextView)findViewById(R.id.tdsValue);
        dRef.child("Sensor").child("b").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    Log.i("firebase","TDS value: " + snapshot.getValue(int.class));

                    tdsPb = (ProgressBar)findViewById(R.id.TDSBar);
                    tdsPb.setProgress(tdsValue);
                    tdsValue = snapshot.getValue(int.class);
                    tdsVal.setText(""+tdsValue);

                }else{
                    tdsPb.setProgress(0);
                    Log.i("firebase", "TDS not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });

    }

    public void waterLevelProgress(){
        waterLevelPb = (ProgressBar)findViewById(R.id.WaterLevelBar);
        waterLevelVal = (TextView)findViewById(R.id.waterLevelValue);
        dRef.child("Sensor").child("c").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if(snapshot.exists()){
                    Log.i("firebase","Water level : " + snapshot.getValue(int.class));

                    waterLevelPb = (ProgressBar)findViewById(R.id.WaterLevelBar);
                    waterLevelPb.setProgress(waterLevelValue);
                    waterLevelValue = snapshot.getValue(int.class);
                    waterLevelVal.setText(""+waterLevelValue);

                }else{
                    Log.i("firebase", "Water level not found");
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });
    }
}