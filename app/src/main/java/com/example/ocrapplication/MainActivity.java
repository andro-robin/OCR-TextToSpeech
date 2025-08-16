package com.example.ocrapplication;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Point;
import android.graphics.Rect;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.IOException;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int PICK_IMAGE = 1;
    //Widgets
    ImageView mainImg;
    Button imgBTN, readBTN;
    TextView textView;

    //Variables
    InputImage inputImage;
    TextRecognizer recognizer;
    public Bitmap imgBitmap;
    TextToSpeech textToSpeech;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        mainImg = findViewById(R.id.mainImg);
        imgBTN = findViewById(R.id.chooseBtn);
        readBTN = findViewById(R.id.readBtn);
        textView = findViewById(R.id.detectTexts);


        imgBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                OpenGallery();
            }
        });


         textToSpeech = new TextToSpeech(this, new TextToSpeech.OnInitListener() {
             @Override
             public void onInit(int status) {

                 if (status != TextToSpeech.ERROR){
                     textToSpeech.setLanguage(Locale.US);
                 }

             }
         });

         readBTN.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {

                 textToSpeech.speak(textView.getText().toString(), TextToSpeech.QUEUE_FLUSH, null);

             }
         });

    }

    private void OpenGallery() {

        Intent getIntent = new Intent(Intent.ACTION_GET_CONTENT);
        getIntent.setType("image/*");

        Intent pickIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        pickIntent.setType("image/*");

        Intent chooseImg = Intent.createChooser(getIntent, "Select Image");
        chooseImg.putExtra(Intent.EXTRA_INITIAL_INTENTS, new Intent[]{pickIntent});

        startActivityForResult(chooseImg, PICK_IMAGE);

    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE){

            if (data != null){

                Byte[] bytesArray = new Byte[0];
                String filePath = null;

                try {
                    inputImage = InputImage.fromFilePath(this, data.getData());
                    Bitmap imageUri = inputImage.getBitmapInternal();

                    Glide.with(MainActivity.this)
                            .load(imageUri)
                            .into(mainImg);

                    Task<Text> results =
                            recognizer.process(inputImage).addOnSuccessListener(new OnSuccessListener<Text>() {
                                @Override
                                public void onSuccess(Text text) {
                                    ProcessTexts(text);
                                }
                            }).addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception e) {
                                    Toast.makeText(MainActivity.this, "Failed", Toast.LENGTH_SHORT).show();
                                }
                            });


                } catch (IOException e) {
                    throw new RuntimeException(e);
                }


            }

        }
    }

    private void ProcessTexts(Text text) {


        String resultText = text.getText();

        for (Text.TextBlock block : text.getTextBlocks()){

            String blockText = block.getText();
            textView.append("\n");
            Point[] blockCorner = block.getCornerPoints();
            Rect blockFrame = block.getBoundingBox();


            for (Text.Line line : block.getLines()){

                String lineText = line.getText();
                textView.append("\n");
                Point[] lineCorner = line.getCornerPoints();
                Rect lineFrame = line.getBoundingBox();

                for (Text.Element element : line.getElements()){

                    textView.append(" ");

                    String elementText = element.getText();
                    textView.append(elementText);
                    Point[] elementCorner = element.getCornerPoints();
                    Rect elementFrame = element.getBoundingBox();



                }

            }

        }

    }


    @Override
    protected void onPause() {

        if (!textToSpeech.isSpeaking()){
            super.onPause();

        }

    }
}