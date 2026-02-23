package com.example.plantscan.ui.voice_search;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.text.method.ScrollingMovementMethod;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.plantscan.MainActivity;
import com.example.plantscan.R;
import com.example.plantscan.databinding.FragmentVoiceSearchBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class VoiceSearchFragment extends Fragment{

    private VoiceSearchViewModel voiceSearchViewModel;
    private FragmentVoiceSearchBinding binding;

    //public static final Integer RecordAudioRequestCode = 1;
    private SpeechRecognizer speechRecognizer;
    private EditText textView;
    private ImageView micButton;
    private TextView boxInfo;
    private ImageView sendButton;
    private TextView tv_msg;
    private Intent speechRecognizerIntent;
    private List<String> allowedWords = Arrays.asList("african violet","aloe vera","anthurium","areca palm","asparagus fern",
            "begonia","bird of paradise","birds nest fern","boston fern","calathea","cast iron plant","chinese evergreen","chinese money plant",
            "christmas cactus","chrysanthemum","ctenanthe","daffodils", "dracaena","dumb cane","elephant ear","english ivy","hyacinth","iron cross begonia",
            "jade plant","kalanchoe","lilium","lily of the valley","money tree","monstera deliciosa","orchid","parlor palm","peace lily","poinsettia",
            "polka dot plant","ponytail palm","pothos","prayer plant","rattlesnake plant","rubber plant","sago palm","schefflera","snake plant","tradescantia",
            "tulip","venus flytrap","yucca","zz plant");
    private Map<String,Boolean> shoppingList;
    private boolean attivo = false;

    public VoiceSearchFragment(){}

    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container, Bundle savedInstanceState) {
        voiceSearchViewModel =
                new ViewModelProvider(this).get(VoiceSearchViewModel.class);

        binding = FragmentVoiceSearchBinding.inflate(inflater, container, false);
        View root = binding.getRoot();

        textView = binding.textSearch;
        micButton = binding.buttonVoiceSearch;
        sendButton=binding.buttonTextSearch;
        boxInfo = binding.boxInfo;
        boxInfo.setMovementMethod(new ScrollingMovementMethod());
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext());
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            Toast.makeText(getContext(),"Speech recognition non disponibile", Toast.LENGTH_LONG).show();
        }

        speechRecognizerIntent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "en-EN");
        speechRecognizerIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "en_EN");


        if(getArguments()!=null && !getArguments().isEmpty() && getArguments().containsKey("plant")){
            String plant=getArguments().getString("plant");
            textView.setText(plant.toLowerCase());
            setSchedaPianta(plant.toLowerCase());
        }

        sendButton.setOnClickListener(view -> {
            String word = textView.getText().toString().trim().toLowerCase(Locale.ROOT);
            if(!word.isEmpty()){
                setSchedaPianta(word);
            } else {
                Toast.makeText(getContext(),"Devi scrivere qualcosa!",Toast.LENGTH_LONG).show();
            }
        });

        speechRecognizer.setRecognitionListener(new RecognitionListener() {

            @Override
            public void onReadyForSpeech(Bundle params) {

            }

            @Override
            public void onBeginningOfSpeech() {
                textView.setText("");
                textView.setHint("I'm listening...");
            }

            @Override
            public void onRmsChanged(float rmsdB) {

            }

            @Override
            public void onBufferReceived(byte[] buffer) {

            }

            @Override
            public void onEndOfSpeech() {
                textView.setHint("Processing...");
            }

            @Override
            public void onError(int error) {
                textView.setHint("I didn't understand, please try again");
            }

            @Override
            public void onResults(Bundle bundle) {
                micButton.setImageResource(R.drawable.ic_not_recording_mic);
                textView.setHint("Search");
                ArrayList<String> data = bundle.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION); // prende i dati ricevuti dall'utente (utente parla al microfono)
                if (data == null || data.isEmpty()) {
                    Toast.makeText(getContext(),"I didn't understand, please try again",Toast.LENGTH_LONG).show();
                    return;
                }
                String words="";
                for (int i=0;i<data.size();i++){
                    words= words+data.get(i).toLowerCase(Locale.ROOT);
                    if(i!=data.size()-1) words= words+" ";
                }
                textView.setText(words);
                if (allowedWords.contains(words.toLowerCase())) {
                   setSchedaPianta(words);
                }
                else{
                    Toast.makeText(getContext(),"Plant not found!",Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {

            }

            @Override
            public void onEvent(int eventType, Bundle params) {

            }

        });

        micButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //permesso utilizzo microfono
                if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.RECORD_AUDIO)
                        != PackageManager.PERMISSION_GRANTED) {
                    requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO);
                    return;
                }

                if (attivo==true){
                    attivo=false;
                    micButton.setImageResource(R.drawable.ic_not_recording_mic);
                    speechRecognizer.stopListening();
                }else if (attivo==false){
                    attivo=true;
                    micButton.setImageResource(R.drawable.ic_recording_mic);
                    speechRecognizer.startListening(speechRecognizerIntent);
                }
            }
        });

        return root;
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
        speechRecognizer.destroy();
    }


    private ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    attivo = true;
                    micButton.setImageResource(R.drawable.ic_recording_mic);
                    speechRecognizer.startListening(speechRecognizerIntent);
                    Log.println(Log.WARN,"ok","ok");
                } else {
                    Toast.makeText(getContext(), "Permesso microfono negato", Toast.LENGTH_SHORT).show();
                    Log.println(Log.WARN,"err","error");
                }
            });

    public void setSchedaPianta(String plant){
        if(allowedWords.contains(plant.toLowerCase())) {
            String plantClass = plant.replace(" ","_");
            String scheda = ((MainActivity) requireActivity()).getPlantCare(plantClass);
            boxInfo.setText(scheda);
        } else {
            Toast.makeText(getContext(),"Plant not found!",Toast.LENGTH_LONG).show();
        }
    }




}


