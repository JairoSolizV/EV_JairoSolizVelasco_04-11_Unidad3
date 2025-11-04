package com.example.ev_jairosolizvelasco_04_11_unidad3;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;

public class mapa extends Fragment implements OnMapReadyCallback {
    private GoogleMap mMap;
    private LatLng baseLocation = new LatLng(-17.7833, -63.1821); // Santa Cruz
    private Marker marker;
    private int bruscoConsecutivos = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_mapa, container, false);
        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager()
                .findFragmentById(R.id.map);
        if (mapFragment != null) mapFragment.getMapAsync(this);
        return view;
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;
        marker = mMap.addMarker(new MarkerOptions()
                .position(baseLocation)
                .title("Inicio")
                .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_GREEN)));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(baseLocation, 15));

        //Zona de alerta (Latitud < -17.8).
        //Si el marcador entra en esa zona, mostrar un mensaje en pantalla: Zona de riesgo.
        if (baseLocation.latitude < -17.8) {
            Toast.makeText(getContext(), "Zona de riesgo", Toast.LENGTH_LONG).show();
        }
    }

    //El marcador debe cambiar su color y título según el tipo de movimiento detectado.
    //Si se detectan 3 movimientos bruscos consecutivos, el marcador debe moverse a una nueva ubicación simulada.
    public void actualizarMarcador(String tipoMovimiento) {
        if (mMap == null || marker == null) return;

        float color = BitmapDescriptorFactory.HUE_GREEN;
        if (tipoMovimiento.equals("Moderado")) color = BitmapDescriptorFactory.HUE_YELLOW;
        else if (tipoMovimiento.equals("Brusco")) {
            color = BitmapDescriptorFactory.HUE_RED;
            bruscoConsecutivos++;
        } else bruscoConsecutivos = 0;

        marker.setTitle(tipoMovimiento);
        marker.setIcon(BitmapDescriptorFactory.defaultMarker(color));

        if (bruscoConsecutivos >= 3) {
            LatLng nuevaUbicacion = new LatLng(baseLocation.latitude + 0.001, baseLocation.longitude + 0.001);
            marker.setPosition(nuevaUbicacion);
            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(nuevaUbicacion, 15));
            bruscoConsecutivos = 0;
        }
    }
}