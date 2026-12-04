package com.example.dziennoc;

import android.os.Bundle;
import android.graphics.Color;
import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class MainActivity extends AppCompatActivity
        implements SensorEventListener {

    LinearLayout layoutMain;
    TextView txtTitle, txtInfo;
    SwitchCompat switchMode;
    Button btnAuto;

    SensorManager sensorManager;
    Sensor lightSensor;

    boolean auto = false;
    boolean night = false;
    boolean zmianaProgramowa = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layoutMain = findViewById(R.id.layoutMain);
        txtTitle = findViewById(R.id.txtTitle);
        txtInfo = findViewById(R.id.txtInfo);
        switchMode = findViewById(R.id.switchMode);
        btnAuto = findViewById(R.id.btnAuto);

        sensorManager = (SensorManager)
                getSystemService(Context.SENSOR_SERVICE);

        lightSensor = sensorManager.getDefaultSensor(
                Sensor.TYPE_LIGHT);

        switchMode.setOnCheckedChangeListener((button, checked) -> {

            if (!zmianaProgramowa) {
                auto = false;

                sensorManager.unregisterListener(this);

                zmienTryb(checked);

                txtInfo.setText("Tryb ręczny");
            }
        });

        btnAuto.setOnClickListener(v -> {

            if (lightSensor != null) {
                auto = true;

                txtInfo.setText("Tryb automatyczny");

                sensorManager.registerListener(
                        this,
                        lightSensor,
                        SensorManager.SENSOR_DELAY_NORMAL);

            } else {
                auto = false;
                txtInfo.setText("Brak czujnika światła");
            }
        });
    }

    private void zmienTryb(boolean noc) {

        night = noc;

        if (noc) {
            layoutMain.setBackgroundColor(Color.DKGRAY);
            txtTitle.setTextColor(Color.WHITE);
            txtInfo.setTextColor(Color.WHITE);
        } else {
            layoutMain.setBackgroundColor(Color.WHITE);
            txtTitle.setTextColor(Color.BLACK);
            txtInfo.setTextColor(Color.BLACK);
        }

        zmianaProgramowa = true;
        switchMode.setChecked(noc);
        zmianaProgramowa = false;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {

        if (!auto) return;

        float lux = event.values[0];

        if (lux < 30 && !night) {
            zmienTryb(true);
        }

        if (lux > 50 && night) {
            zmienTryb(false);
        }

        txtInfo.setText("AUTO - " + lux + " lx");
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (auto && lightSensor != null) {
            sensorManager.registerListener(
                    this,
                    lightSensor,
                    SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();

        sensorManager.unregisterListener(this);
    }
}