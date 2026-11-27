package com.example.trybdziennoc;

import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    LinearLayout layout;
    ImageView obrazek;
    SwitchCompat przelacznik;
    Button przyciskAuto;
    SeekBar suwak;

    SensorManager sensorManager;
    Sensor czujnik;

    boolean noc = false;
    boolean auto = false;
    boolean zarejestrowany = false;
    boolean zmianaZCzujnika = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        layout = findViewById(R.id.layout);
        obrazek = findViewById(R.id.obrazek);
        przelacznik = findViewById(R.id.przelacznik);
        przyciskAuto = findViewById(R.id.przyciskAuto);
        suwak = findViewById(R.id.suwak);

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        czujnik = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        przelacznik.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (!zmianaZCzujnika) {
                stopAutoMode();
                applyDayNight(isChecked);
            }
        });

        przyciskAuto.setOnClickListener(v -> {
            if (czujnik == null) {
                Toast.makeText(this, "Brak czujnika światła", Toast.LENGTH_SHORT).show();
            } else {
                auto = true;
                registerLightSensorIfNeeded();
            }
        });

        suwak.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                obrazek.setAlpha(progress / 100f);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        applyDayNight(false);
    }

    void applyDayNight(boolean night) {
        noc = night;

        if (night) {
            layout.setBackgroundColor(Color.DKGRAY);
            przelacznik.setTextColor(Color.WHITE);
            obrazek.setImageResource(R.drawable.ic_moon);
        } else {
            layout.setBackgroundColor(Color.WHITE);
            przelacznik.setTextColor(Color.BLACK);
            obrazek.setImageResource(R.drawable.ic_sun);
        }
    }

    void applySensorMode(boolean night) {
        zmianaZCzujnika = true;
        przelacznik.setChecked(night);
        zmianaZCzujnika = false;
        applyDayNight(night);
    }

    void registerLightSensorIfNeeded() {
        if (auto && !zarejestrowany) {
            zarejestrowany = sensorManager.registerListener(this, czujnik, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    void stopAutoMode() {
        auto = false;
        sensorManager.unregisterListener(this);
        zarejestrowany = false;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float lux = event.values[0];

        if (lux < 30 && !noc) {
            applySensorMode(true);
        } else if (lux > 50 && noc) {
            applySensorMode(false);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
    }

    @Override
    protected void onResume() {
        super.onResume();
        registerLightSensorIfNeeded();
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        zarejestrowany = false;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        sensorManager.unregisterListener(this);
    }
}