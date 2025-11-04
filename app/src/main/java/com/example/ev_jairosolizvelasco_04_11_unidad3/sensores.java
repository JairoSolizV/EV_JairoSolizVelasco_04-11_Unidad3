package com.example.ev_jairosolizvelasco_04_11_unidad3;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class sensores extends Fragment implements SensorEventListener {
    private SensorManager sensorManager;
    private Sensor accelerometer, gyroscope;
    private TextView accelText, gyroText, movementText;
    private ArrayList<float[]> historial = new ArrayList<>();
    private int bruscoCount = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sensores, container, false);
        accelText = view.findViewById(R.id.accelText);
        gyroText = view.findViewById(R.id.gyroText);
        movementText = view.findViewById(R.id.movementText);

        sensorManager = (SensorManager) getActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_NORMAL);
        sensorManager.registerListener(this, gyroscope, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            //Usa estructuras if, else if o switch para mostrar el tipo de movimiento en pantalla.
            float x = event.values[0], y = event.values[1], z = event.values[2];
            accelText.setText("Accel\nX: " + x + "\nY: " + y + "\nZ: " + z);

            if (historial.size() >= 10) historial.remove(0);
            historial.add(new float[]{x, y, z});

            //Suave: valores entre -2 y 2.
            //Brusco: valores mayores a +5 y -5.
            //Moderado: valores entre -5 y -2 o 2 y 5.

            String tipo = "Suave";
            if (Math.abs(x) > 5 || Math.abs(y) > 5 || Math.abs(z) > 5) {
                tipo = "Brusco";
                bruscoCount++;
            } else if (Math.abs(x) > 2 || Math.abs(y) > 2 || Math.abs(z) > 2) {
                tipo = "Moderado";
            }

            movementText.setText("Movimiento: " + tipo);

            mapa mapaFragment = (mapa) getActivity().getSupportFragmentManager().findFragmentById(R.id.map);
            if (mapaFragment != null) {
                mapaFragment.actualizarMarcador(tipo);
            }

        }

        //Usa estructuras if, else if o switch para mostrar el tipo de movimiento en pantalla.
        if (event.sensor.getType() == Sensor.TYPE_GYROSCOPE) {
            float x = event.values[0], y = event.values[1], z = event.values[2];
            gyroText.setText("Gyro\nX: " + x + "\nY: " + y + "\nZ: " + z);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {

    }

}
