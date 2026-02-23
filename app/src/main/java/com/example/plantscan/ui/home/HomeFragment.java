package com.example.plantscan.ui.home;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.plantscan.MainActivity;
import com.example.plantscan.R;
import com.example.plantscan.databinding.FragmentHomeBinding;

import java.util.Random;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;

    private final String[] tipPlants = new String[]{
            "aloe vera", "monstera deliciosa", "orchid", "snake plant", "peace lily"
    };

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {

        binding = FragmentHomeBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        SharedPreferences sp = requireActivity().getSharedPreferences("plantscan", Context.MODE_PRIVATE);

        // Consiglio del giorno 
        String today = java.time.LocalDate.now().toString();  // es: "2026-02-08"
        String savedDay = sp.getString("tip_day", null);

        String tipPlant;
        if (!today.equals(savedDay)) {
            tipPlant = tipPlants[new Random().nextInt(tipPlants.length)];
            sp.edit()
                    .putString("tip_day", today)
                    .putString("tip_plant", tipPlant)
                    .apply();
        } else {
            tipPlant = sp.getString("tip_plant", tipPlants[0]);
        }

        binding.tvTipPlant.setText(tipPlant);
        binding.btnOpenTip.setOnClickListener(v -> openPlantInfo(v, tipPlant));

        // Ultima pianta riconosciuta
        String lastPlant = sp.getString("lastPlant", null);

        if (lastPlant == null || lastPlant.trim().isEmpty()) {
            binding.tvLastPlant.setText("Nessuna ancora");
        } else {
            binding.tvLastPlant.setText(lastPlant);
        }

        binding.btnOpenLast.setOnClickListener(v -> {
            if (lastPlant == null || lastPlant.trim().isEmpty()) {
                Toast.makeText(getContext(), "Nessuna pianta riconosciuta ancora", Toast.LENGTH_SHORT).show();
                return;
            }
            openPlantInfo(v, lastPlant);
        });

        return root;
    }

    private void openPlantInfo(View view, String plantRaw) {
        String plant = MainActivity.normalizePlantName(plantRaw);

        Bundle b = new Bundle();
        b.putString("plant", plant);

        Navigation.findNavController(view).navigate(R.id.navigation_voice_search, b);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}

