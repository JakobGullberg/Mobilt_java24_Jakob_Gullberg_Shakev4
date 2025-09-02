package com.example.uppgift1shakev4;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.graphics.Color;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer, gyroscope, lightSensor;
    private TextView tvAccelerometer, tvGyro, tvLight;
    private TextView tvSensitivity; // NYTT
    private ImageView ivBall;
    private Button btnToggleSensor;
    private Switch switchShake;
    private SeekBar seekBarSensitivity;

    private boolean useAccelerometer = true;
    private boolean shakeDetection = false;
    private float shakeThreshold = 1.2f; // Grundnivå
    private long lastShakeTime = 0; // Cooldown för shake
    private SensorEvent lastAccelerometerEvent = null; // Sparar senaste accelerometer
    private float currentRotation = 0f; // Ackumulerad rotation för bilden


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Hämta UI-komponenter
        tvAccelerometer = findViewById(R.id.tvAccelerometer);
        tvGyro = findViewById(R.id.tvGyro);
        tvLight = findViewById(R.id.tvLight);
        tvSensitivity = findViewById(R.id.tvSensitivity); // NYTT
        ivBall = findViewById(R.id.ivBall);
        btnToggleSensor = findViewById(R.id.btnToggleSensor);
        switchShake = findViewById(R.id.switchShake);
        seekBarSensitivity = findViewById(R.id.seekBarSensitivity);

        // Visa initialt värde i texten
        tvSensitivity.setText("Sensitivity: " + shakeThreshold); // NYTT

        // SensorManager och sensorer
        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        lightSensor = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT);

        // Knapp för att byta mellan sensorer
        btnToggleSensor.setOnClickListener(v -> {
            useAccelerometer = !useAccelerometer;
            String current = useAccelerometer ? "Accelerometer" : "Gyroskop";
            Toast.makeText(this, "Nu används: " + current, Toast.LENGTH_SHORT).show();
        });

        // Switch för shake detection
        switchShake.setOnCheckedChangeListener((buttonView, isChecked) -> {
            shakeDetection = isChecked;
        });

        // SeekBar för känslighet
        seekBarSensitivity.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                shakeThreshold = 1.5f + (progress * 0.5f);
                tvSensitivity.setText("Sensitivity: " + shakeThreshold); // NYTT
            }
            @Override public void onStartTrackingTouch(SeekBar seekBar) {}
            @Override public void onStopTrackingTouch(SeekBar seekBar) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL);
        if (lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (useAccelerometer && event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            tvAccelerometer.setText("Acc: x=" + x + ", y=" + y + ", z=" + z);

            lastAccelerometerEvent = event; // Spara senaste accelerometerdata


            // Shake detection
            float acceleration = (float) Math.sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH;
            long now = System.currentTimeMillis(); // tid i ms sedan enheten startade
            if (shakeDetection && acceleration > shakeThreshold && now - lastShakeTime > 2000) { // 1s cooldown
                Toast.makeText(this, "SHAKE DETECTED!", Toast.LENGTH_SHORT).show();
                Log.d("SENSOR", "Shake: " + acceleration);
                btnToggleSensor.setBackgroundColor(Color.RED); // ändra färg
                lastShakeTime = now; // uppdatera cooldown-tid
            } else {
                btnToggleSensor.setBackgroundColor(Color.GREEN);
            }

        }

        if (!useAccelerometer && event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];
            tvGyro.setText("Gyro: x=" + x + ", y=" + y + ", z=" + z);

            lastAccelerometerEvent = event; // Spara senaste accelerometer

            // Ackumulera gyroskopets rotation
            currentRotation += x * 10; // justera multiplikator om det behövs

            if (lastAccelerometerEvent != null) {
                float ax = lastAccelerometerEvent.values[0];
                float ay = lastAccelerometerEvent.values[1];
                float az = lastAccelerometerEvent.values[2];

                // Räknar ut rotation runt X-axeln (roll) i grader
                float roll = (float) Math.toDegrees(Math.atan2(ay, az));

                // Sätt rotationen på ikonen, inverterad för korrekt orientering
                ivBall.setRotation(-roll);
            }

        }


        if (event.sensor.getType() == Sensor.TYPE_LIGHT) {
            float lux = event.values[0];
            tvLight.setText("Light: " + lux + " lx");

            // Ändra bakgrundsfärg beroende på ljusstyrka
            if (lux < 50) {
                getWindow().getDecorView().setBackgroundColor(Color.DKGRAY);
            } else if (lux < 500) {
                getWindow().getDecorView().setBackgroundColor(Color.LTGRAY);
            } else {
                getWindow().getDecorView().setBackgroundColor(Color.WHITE);
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}
