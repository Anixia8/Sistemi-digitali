package com.example.plantscan.ui.image_search;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.ThumbnailUtils;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.example.plantscan.MainActivity;
import com.example.plantscan.R;
import com.example.plantscan.databinding.FragmentIcCameraBinding;


public class ic_cameraFragment extends Fragment {
    private FragmentIcCameraBinding binding;
    ImageView imageView;
    Button pictureButton;
    TextView result;
    Button plantInfoButton;
    int imageSize = 224;
    public ic_cameraFragment(){}

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(cameraIntent, 1);
    }

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,Bundle savedInstanceState) {
        
        binding = FragmentIcCameraBinding.inflate(inflater, container, false);
        View root = binding.getRoot();


        result = binding.result;
        imageView = binding.imageView;
        pictureButton = binding.takePictureButton;
        plantInfoButton =binding.plantInfoButton;


        pictureButton.setOnClickListener(view -> {
            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                    == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                requestPermissions(new String[]{Manifest.permission.CAMERA}, 100);
            }
        });

        plantInfoButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(result.getText()==null || result.getText().toString().length()==0){
                    Toast.makeText(getContext(),"You need to take a picture of the plant!",Toast.LENGTH_LONG).show();
                }
                else if(result.getText()=="Unknown") Toast.makeText(getContext(),"Can't recognise the plant!",Toast.LENGTH_LONG).show();
                else{
                    Bundle bundle= new Bundle();

                    bundle.putString("plant",result.getText().toString());
                  Navigation.findNavController(view).navigate(R.id.action_navigation_image_search_to_navigation_voice_search,bundle);
                }
            }
        });
        return root;
    }



    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        String res;
        if (requestCode == 1 && resultCode == -1) {
            Bitmap image = (Bitmap) data.getExtras().get("data");
            int dimension = Math.min(image.getWidth(), image.getHeight());
            image = ThumbnailUtils.extractThumbnail(image, dimension, dimension);
            imageView.setImageBitmap(image);

            image = Bitmap.createScaledBitmap(image, imageSize, imageSize, false);

            res = ((MainActivity) requireActivity()).classifyImage(image);

            if (res == null || res.equals("none")) {
                result.setText("Unknown");
            } else {
                // usa la funzione in MainActivity
                String plantName = MainActivity.normalizePlantName(res);

                result.setText(plantName);

                // Salva ultima pianta
                requireActivity()
                        .getSharedPreferences("plantscan", android.content.Context.MODE_PRIVATE)
                        .edit()
                        .putString("lastPlant", plantName)
                        .apply();
            }
        }

    }


    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 100) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                // ✅ qui apri subito la fotocamera
                openCamera();

            } else {
                Toast.makeText(getContext(),
                        "Permesso fotocamera negato",
                        Toast.LENGTH_SHORT).show();
            }
        }
    }

}
