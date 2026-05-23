package com.example.learning_sensor;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView tvX, tvY, tvZ, tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        // Inisialisasi TextView
        tvX      = findViewById(R.id.tvX);
        tvY      = findViewById(R.id.tvY);
        tvZ      = findViewById(R.id.tvZ);
        tvStatus = findViewById(R.id.tvStatus);

        // Inisialisasi SensorManager
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        // Cek ketersediaan accelerometer
        if (sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) != null) {
            accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            tvStatus.setText("✅ Accelerometer tersedia");
        } else {
            tvStatus.setText("❌ Accelerometer tidak tersedia di perangkat ini");
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Daftarkan listener saat activity aktif
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Lepas listener saat activity tidak aktif (hemat baterai)
        sensorManager.unregisterListener(this);
    }

    // Dipanggil setiap ada data baru dari sensor
    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0]; // Sumbu X (kiri/kanan)
            float y = event.values[1]; // Sumbu Y (atas/bawah)
            float z = event.values[2]; // Sumbu Z (depan/belakang)

            tvX.setText(String.format("X : %.4f m/s²", x));
            tvY.setText(String.format("Y : %.4f m/s²", y));
            tvZ.setText(String.format("Z : %.4f m/s²", z));
        }
    }

    // Dipanggil jika akurasi sensor berubah
    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        String acc;
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:   acc = "Tinggi";  break;
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM: acc = "Sedang"; break;
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:    acc = "Rendah"; break;
            default: acc = "Tidak diketahui";
        }
        tvStatus.setText("Akurasi sensor: " + acc);
    }
}