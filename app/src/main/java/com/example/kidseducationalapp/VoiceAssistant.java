package com.example.kidseducationalapp;

import java.util.Random;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;

import android.Manifest;
import android.content.pm.PackageManager;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class VoiceAssistant extends AppCompatActivity {

    TextView txtResult;
    TextToSpeech tts;
    ImageView imgPreview;

    // AI Image Display
    ImageView aiImage;



    // Quiz Mode Fields
    private String[] quizQuestions = {
            "What is 2 plus 2?",
            "What is the color of the sky?",
            "How many days are there in a week?",
            "A is for?",
            "What sound does a cow make?",

            // Body Parts (5)
            "What do you use to see?",
            "What do you use to hear?",
            "How many hands do you have?",
            "What do you use to smell?",
            "What do you use to walk?",

            // Alphabets (5)
            "What letter comes after A?",
            "What letter comes after B?",
            "What letter comes after C?",
            "Which letter is for Apple?",
            "Which letter is for Ball?",

            // Daily Routine (4)
            "What do you do after waking up?",
            "What do you eat in the morning?",
            "What do you do before sleeping?",
            "When do you brush your teeth?",

            // Fruits (4)
            "Which fruit is red and keeps the doctor away?",
            "Which fruit is yellow and monkeys love?",
            "Which fruit is orange and juicy?",
            "Which fruit is small and purple?",

            // Birds (3)
            "Which bird says quack quack?",
            "Which bird is colorful and can talk?",
            "Which bird is known as the king of birds?",

            // Numbers (2)
            "What comes after number 5?",
            "How many legs does a spider have?",

            // Colors (1)
            "What color is grass?",

            // Flowers (2)
            "Which flower is red and given on Valentine's Day?",
            "Which flower grows in water and is pink?"
    };

    private String[] quizAnswers = {
            "4",
            "blue",
            "7",
            "apple",
            "moo",

            // Body Parts Answers
            "eyes",
            "ears",
            "2",
            "nose",
            "legs",

            // Alphabet Answers
            "b",
            "c",
            "d",
            "a",
            "b",

            // Daily Routine Answers
            "brush",
            "breakfast",
            "sleep",
            "morning",

            // Fruits Answers
            "apple",
            "banana",
            "orange",
            "grapes",

            // Birds Answers
            "duck",
            "parrot",
            "eagle",

            // Numbers Answers
            "6",
            "8",

            // Colors Answer
            "green",

            // Flowers Answers
            "rose",
            "lotus"
    };

    // Image Quiz Questions (Added)
    private int[] quizImages = {
            R.drawable.apple,
            R.drawable.cat,
            R.drawable.rose2,
            R.drawable.dog,
            R.drawable.eyes
    };

    private String[] quizImageAnswers = {
            "apple",
            "cat",
            "Rose",
            "dog",
            "eyes"
    };

    // Smart AI Answer Helper + Images
    private String getSmartAnswer(String question) {

        // Hide image first
        aiImage.setVisibility(ImageView.GONE);

        // Fruits
        if (question.contains("fruit")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.fruits);
            return "Fruits are yummy and healthy! Like apples and bananas.";
        }

        // Birds
        if (question.contains("bird")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.birds);
            return "Birds are animals that can fly. Like parrots and pigeons.";
        }

        // Colors
        if (question.contains("color") || question.contains("colour")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.colors);
            return "Colors make the world beautiful! Red, blue, green and more.";
        }

        // Flowers
        if (question.contains("flower")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.flowers);
            return "Flowers are pretty plants. Roses and lotus are flowers!";
        }

        // Body Parts
        if (question.contains("body part") || question.contains("body")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.bodyparts);
            return "Our body has parts like eyes, lips, heart, hands and legs.";
        }

        // Numbers
        if (question.contains("number")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.numbers);
            return "Numbers help us count things like 1, 2, 3, 4!";
        }

        // Fingers
        if (question.contains("finger")) {
            aiImage.setVisibility(ImageView.VISIBLE);
            aiImage.setImageResource(R.drawable.fingers);
            return "Names of fingers are thumb, index finger, middle finger, ring finger, and pinky finger!";
        }

        return "I don't know the answer yet. Try asking something else!";
    }



    private int quizIndex = 0;
    private boolean inQuizMode = false;

    // Random Quiz Mode
    private boolean isImageQuestion = false;
    private Random random = new Random();

    // Quiz ImageView
    ImageView imgQuiz;

    private String lastDetectedObject = "";



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_voiceassistant);

        // --- NEW: Back button ---
        ImageView btnBackArrow = findViewById(R.id.btnBackArrow);
        btnBackArrow.setOnClickListener(v -> {
            finish();
            overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
        });

        // --- NEW: Staggered entrance animations ---
        View topBar = findViewById(R.id.topBar);
        View resultBox = findViewById(R.id.resultBox);
        View buttonsSection = findViewById(R.id.buttonsSection);
        View hintSection = findViewById(R.id.hintSection);
        Button btnCommandsAnim = findViewById(R.id.btnCommands);

        topBar.setAlpha(0f);
        resultBox.setAlpha(0f);
        buttonsSection.setAlpha(0f);
        hintSection.setAlpha(0f);
        btnCommandsAnim.setAlpha(0f);

        new Handler().postDelayed(() ->
            topBar.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in_slide_down)), 100);
        new Handler().postDelayed(() ->
            resultBox.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in)), 250);
        new Handler().postDelayed(() ->
            buttonsSection.startAnimation(AnimationUtils.loadAnimation(this, R.anim.pop_in)), 400);
        new Handler().postDelayed(() ->
            hintSection.startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up_fade_in)), 550);
        new Handler().postDelayed(() ->
            btnCommandsAnim.startAnimation(AnimationUtils.loadAnimation(this, R.anim.scale_up_fade_in)), 700);

        topBar.setAlpha(1f);
        resultBox.setAlpha(1f);
        buttonsSection.setAlpha(1f);
        hintSection.setAlpha(1f);
        btnCommandsAnim.setAlpha(1f);
        // --- END NEW ---

        Button btnVoice = findViewById(R.id.btnVoice);
        Button btnImage = findViewById(R.id.btnImage);
        txtResult = findViewById(R.id.txtResult);

        imgPreview = findViewById(R.id.imgPreview);

        // Connect AI Image View
        aiImage = findViewById(R.id.imgPreview);


        // Quiz ImageView (Must Exist in XML)
        imgQuiz = findViewById(R.id.imgQuiz);
        imgQuiz.setVisibility(ImageView.GONE);

        // Text to Speech
        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(Locale.US);
                tts.setSpeechRate(0.6f);
            }
        });

        // Bounce on click for buttons
        btnVoice.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            startVoiceInput();
        });
        btnImage.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            checkCameraPermission();
        });

        // Gallery Upload Button
        Button btnGallery = findViewById(R.id.btnGallery);
        btnGallery.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            openGallery();
        });

        Button btnCommands = findViewById(R.id.btnCommands);

        btnCommands.setOnClickListener(v -> {
            v.startAnimation(AnimationUtils.loadAnimation(this, R.anim.bounce));
            Intent intent =
                    new Intent(VoiceAssistant.this, CommandsActivity.class);

            startActivity(intent);
            overridePendingTransition(R.anim.slide_in_right, R.anim.slide_out_left);
        });

    }

    // Voice Input
    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        startActivityForResult(intent, 100);
    }

    // Camera Input
    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, 200);
    }

    // Gallery Input
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, 400);
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{Manifest.permission.CAMERA},
                    300
            );
        } else {
            openCamera();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions,
                                           int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 300) {
            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                txtResult.setText("Camera permission denied");
            }
        }
    }

    // Handle Results
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) return;

        // Voice Result
        if (requestCode == 100) {

            ArrayList<String> result =
                    data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);

            if (result != null && !result.isEmpty()) {

                String voiceText = result.get(0);
                txtResult.setText("You said: " + voiceText);

                processAI(voiceText);
            }

        }

        // Camera Result
        if (requestCode == 200) {

            Bitmap image = (Bitmap) data.getExtras().get("data");

            txtResult.setText("Image received");
            speak("Nice picture! Let's learn together.");

            imgPreview.setImageBitmap(image);

            // AI Detection
            AIImageAnalyzer.analyze(image, txtResult, imgPreview,
                    objectName -> {
                        speak("This is a " + objectName);
                        lastDetectedObject = objectName;
                        playAnimationForObject(objectName, "");
                    });
        }

        // Gallery Result
        if (requestCode == 400) {
            try {
                Uri imageUri = data.getData();
                Bitmap image;

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.Source source = ImageDecoder.createSource(getContentResolver(), imageUri);
                    image = ImageDecoder.decodeBitmap(source, (decoder, info, src) -> {
                        decoder.setMutableRequired(true);
                        decoder.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
                    });
                } else {
                    image = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                }

                txtResult.setText("Image uploaded!");
                speak("Nice picture! Let me look at it.");

                imgPreview.setImageBitmap(image);

                // AI Detection
                AIImageAnalyzer.analyze(image, txtResult, imgPreview,
                        objectName -> {
                            speak("This is a " + objectName);
                            lastDetectedObject = objectName;
                            playAnimationForObject(objectName, "");
                        });

            } catch (Exception e) {
                txtResult.setText("Error loading image: " + e.getMessage());
            }
        }

    }

// Helper method to detect object from AI text
        private String detectObjectFromText (String aiText){
            String[] objects = {"apple", "ball", "butterfly", "cat", "dog", "rose"}; // Add more objects
            for (String obj : objects) {
                if (aiText.contains(obj)) return obj;
            }
            return "";
        }





    // Ask Random Quiz Question (Text or Image)
    private void askNextQuizQuestion() {

        isImageQuestion = random.nextBoolean();

        if (isImageQuestion) {

            imgQuiz.setVisibility(ImageView.VISIBLE);
            imgQuiz.setImageResource(quizImages[quizIndex]);

            String question = "What is this picture?";
            txtResult.setText(question);
            speak(question);

        } else {

            imgQuiz.setVisibility(ImageView.GONE);

            String question = quizQuestions[quizIndex];
            txtResult.setText(question);
            speak(question);
        }
    }

    // AI Logic
    private void processAI(String input) {

        String response;
        input = input.toLowerCase();

        // ===== QUIZ MODE: Stop commands first =====
        if (inQuizMode &&
                (input.contains("stop quiz") || input.contains("exit quiz") ||
                 input.contains("quit quiz") || input.contains("stop game") ||
                 input.contains("exit game") || input.contains("stop"))) {

            inQuizMode = false;
            quizIndex = 0;
            imgQuiz.setVisibility(ImageView.GONE);

            response = "Okay! Quiz stopped. You can play again anytime!";
            txtResult.setText(response);
            speak(response);
            return;
        }

        // ===== QUIZ MODE: Handle answers =====
        if (inQuizMode) {

            String childAnswer = input.trim().toLowerCase();
            String correctAnswer;

            if (isImageQuestion) {
                correctAnswer = quizImageAnswers[quizIndex].toLowerCase();
            } else {
                correctAnswer = quizAnswers[quizIndex].toLowerCase();
            }

            if (childAnswer.contains(correctAnswer)) {
                response = "Correct! Well done!";
            } else {
                response = "Oops! The right answer is " + correctAnswer;
            }

            txtResult.setText(response);
            speak(response);

            quizIndex++;

            // Quiz Finished
            if (quizIndex >= quizQuestions.length) {
                inQuizMode = false;
                txtResult.postDelayed(() -> {
                    String finishMsg = "Great job! Quiz completed!";
                    txtResult.setText(finishMsg);
                    speak(finishMsg);
                    imgQuiz.setVisibility(ImageView.GONE);
                }, 2000);
                return;
            }

            // Ask Next Question after delay
            txtResult.postDelayed(this::askNextQuizQuestion, 2000);
            return;
        }

        // ===== Start Quiz / Game Mode =====
        if (input.contains("quiz time") || input.contains("game time") ||
            input.contains("play game") || input.contains("let's play") ||
            input.contains("start quiz") || input.contains("start game")) {

            inQuizMode = true;
            quizIndex = 0;

            response = "Yay! Let's start the quiz!";
            txtResult.setText(response);
            speak(response);

            txtResult.postDelayed(this::askNextQuizQuestion, 1500);
            return;
        }

        // ===== Animation actions for detected objects =====
        if (!lastDetectedObject.isEmpty()) {
            if (input.contains("flying") || input.contains("is flying")) {
                playAnimationForObject(lastDetectedObject, "flying");
                return;
            }
            if (input.contains("running") || input.contains("is running")) {
                playAnimationForObject(lastDetectedObject, "running");
                return;
            }
        }

        // ===== VIDEO PLAY COMMANDS (opens VideoPlayerActivity) =====
        if (input.contains("play alphabet video") || input.contains("play abc")) {
            response = "Let's watch Alphabet video!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "ABC");
            startActivity(intent);
            return;
        }
        if (input.contains("play number") || input.contains("play math")) {
            response = "Great! Let's learn Numbers!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "MATH");
            startActivity(intent);
            return;
        }
        if (input.contains("play poem") || input.contains("play rhyme") || input.contains("twinkle")) {
            response = "Okay! Let's enjoy Rhymes!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "RHYME");
            startActivity(intent);
            return;
        }
        if (input.contains("play animal")) {
            response = "Yay! Let's watch Animal videos!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "ANIMALS");
            startActivity(intent);
            return;
        }
        if (input.contains("play color") || input.contains("play colour")) {
            response = "Let's learn Colors together!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "COLORS");
            startActivity(intent);
            return;
        }
        if (input.contains("play shape")) {
            response = "Shapes are fun! Let's watch!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "SHAPES");
            startActivity(intent);
            return;
        }

        // ===== OPEN LIBRARY / SHOW VIDEO LIST =====
        if (input.contains("open library") || input.contains("show video") ||
            input.contains("video list") || input.contains("show library")) {
            response = "Opening your video library!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, KidsLibraryActivity.class);
            startActivity(intent);
            return;
        }

        // ===== CATEGORY BROWSING (opens KidsLibraryActivity) =====
        if (input.contains("alphabet") || input.contains("abc")) {
            response = "Let's learn Alphabets!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "ABC");
            startActivity(intent);
            return;
        }
        if (input.contains("number") && !input.contains("play")) {
            response = "Great! Let's learn Numbers!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "MATH");
            startActivity(intent);
            return;
        }
        if (input.contains("animal") && !input.contains("favorite animal") && !input.contains("play")) {
            response = "Yay! Animals are fun! Let's watch!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "ANIMALS");
            startActivity(intent);
            return;
        }
        if (input.contains("rhyme") || input.contains("poem")) {
            response = "Let's enjoy some Rhymes!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "RHYME");
            startActivity(intent);
            return;
        }
        if (input.contains("shape") && !input.contains("favorite shape") && !input.contains("play")) {
            response = "Shapes are exciting! Let's watch!";
            txtResult.setText(response);
            speak(response);
            Intent intent = new Intent(this, VideoPlayerActivity.class);
            intent.putExtra("category", "SHAPES");
            startActivity(intent);
            return;
        }

        // ===== "TELL ME ABOUT" TOPICS (with images) =====
        if (input.contains("tell me about") || input.contains("about")) {
            response = getSmartAnswer(input);
            txtResult.setText(response);
            speak(response);
            return;
        }

        // ===== TABLES =====
        if (input.contains("table") || input.contains("multiplication")) {
            response = "Let's learn multiplication tables!";
            txtResult.setText(response);
            speak(response);
            return;
        }

        // ===== GREETINGS & BASIC CHAT =====
        if (input.contains("hello") || input.contains("hi")) {
            response = "Hello my friend! How are you?";
            txtResult.setText(response);
            speak(response);
            return;
        }
        if (input.contains("how are you")) {
            response = "I am happy and ready to learn with you! What would you like to learn today? Try watching learning songs, stories, or games!";
            txtResult.setText(response);
            speak(response);
            return;
        }
        if (input.contains("i am fine") || input.contains("i'm fine") || input.contains("i am good")) {
            response = "That's great! What would you like to learn today? Try watching learning songs, stories, or games!";
            txtResult.setText(response);
            speak(response);
            return;
        }
        if (input.contains("what is your name") || input.contains("your name")) {
            response = "I am your learning buddy! How can I help you?";
            txtResult.setText(response);
            speak(response);
            return;
        }
        if (input.contains("thank you") || input.contains("thanks")) {
            response = "You're welcome! Happy to help you learn!";
            txtResult.setText(response);
            speak(response);
            return;
        }
        if (input.contains("bye") || input.contains("goodbye")) {
            response = "Bye bye! See you next time! Keep learning!";
            txtResult.setText(response);
            speak(response);
            return;
        }

        // ===== A-Z ALPHABET QUESTIONS =====
        if (input.contains("a for") || input.contains("a is for")) { response = "A is for Apple!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("b for") || input.contains("b is for")) { response = "B is for Ball!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("c for") || input.contains("c is for")) { response = "C is for Cat!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("d for") || input.contains("d is for")) { response = "D is for Dog!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("e for") || input.contains("e is for")) { response = "E is for Elephant!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("f for") || input.contains("f is for")) { response = "F is for Fish!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("g for") || input.contains("g is for")) { response = "G is for Goat!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("h for") || input.contains("h is for")) { response = "H is for Hen!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("i for") || input.contains("i is for")) { response = "I is for Ice Cream!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("j for") || input.contains("j is for")) { response = "J is for Jug!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("k for") || input.contains("k is for")) { response = "K is for Kite!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("l for") || input.contains("l is for")) { response = "L is for Lion!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("m for") || input.contains("m is for")) { response = "M is for Mango!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("n for") || input.contains("n is for")) { response = "N is for Nest!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("o for") || input.contains("o is for")) { response = "O is for Orange!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("p for") || input.contains("p is for")) { response = "P is for Parrot!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("q for") || input.contains("q is for")) { response = "Q is for Queen!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("r for") || input.contains("r is for")) { response = "R is for Rabbit!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("s for") || input.contains("s is for")) { response = "S is for Sun!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("t for") || input.contains("t is for")) { response = "T is for Tiger!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("u for") || input.contains("u is for")) { response = "U is for Umbrella!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("v for") || input.contains("v is for")) { response = "V is for Van!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("w for") || input.contains("w is for")) { response = "W is for Watch!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("x for") || input.contains("x is for")) { response = "X is for Xylophone!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("y for") || input.contains("y is for")) { response = "Y is for Yak!"; txtResult.setText(response); speak(response); return; }
        if (input.contains("z for") || input.contains("z is for")) { response = "Z is for Zebra!"; txtResult.setText(response); speak(response); return; }

        // ===== KNOWLEDGE Q&A =====
        if (input.contains("what is your favorite colour") || input.contains("favorite color")) {
            response = "I like all colors! But blue is very pretty.";
        } else if (input.contains("what is your favorite animal")) {
            response = "I love puppies and kittens!";
        } else if (input.contains("what is your favorite shape")) {
            response = "I like circles! They are fun!";
        } else if (input.contains("capital of france")) {
            response = "The capital of France is Paris!";
        } else if (input.contains("capital of india")) {
            response = "The capital of India is New Delhi!";
        } else if (input.contains("how many days in a week") || input.contains("days in a week")) {
            response = "There are 7 days in a week! Monday, Tuesday, Wednesday, Thursday, Friday, Saturday, Sunday.";
        } else if (input.contains("how many months in a year") || input.contains("months in a year")) {
            response = "There are 12 months in a year! January, February, March, April, May, June, July, August, September, October, November, December.";
        } else if (input.contains("how many fingers")) {
            response = "We have 10 fingers!";
        } else if (input.contains("how many wheels does a car have")) {
            response = "A car has 4 wheels!";
        } else if (input.contains("what is the sun") || input.contains("about the sun")) {
            response = "The Sun is a big star that gives us light and warmth!";
        } else if (input.contains("what is the moon") || input.contains("about the moon")) {
            response = "The Moon shines in the night sky!";
        } else if (input.contains("what comes after a")) {
            response = "After A comes B!";
        } else if (input.contains("what comes after 1")) {
            response = "After 1 comes 2!";
        } else if (input.contains("colour is the sky") || input.contains("color is the sky") || input.contains("color of the sky")) {
            response = "The sky is blue!";
        } else if (input.contains("colour is grass") || input.contains("color is grass") || input.contains("color of grass")) {
            response = "Grass is green!";
        } else if (input.contains("sound does a cow make") || input.contains("cow sound")) {
            response = "A cow goes moo!";
        } else if (input.contains("sound does a cat make") || input.contains("cat sound")) {
            response = "A cat goes meow!";
        } else if (input.contains("sound does a dog make") || input.contains("dog sound")) {
            response = "A dog goes woof woof!";
        } else if (input.contains("sound does a duck make") || input.contains("duck sound")) {
            response = "A duck goes quack quack!";
        } else if (input.contains("sound does a lion make") || input.contains("lion sound")) {
            response = "A lion goes roar!";

        // ===== MATH QUESTIONS =====
        } else if (input.contains("1 + 1") || input.contains("1 plus 1")) {
            response = "1 plus 1 is 2!";
        } else if (input.contains("2 + 2") || input.contains("2 plus 2")) {
            response = "2 plus 2 equals 4!";
        } else if (input.contains("3 + 3") || input.contains("3 plus 3")) {
            response = "3 plus 3 equals 6!";
        } else if (input.contains("4 + 4") || input.contains("4 plus 4")) {
            response = "4 plus 4 equals 8!";
        } else if (input.contains("5 + 3") || input.contains("5 plus 3")) {
            response = "5 plus 3 equals 8!";
        } else if (input.contains("5 + 5") || input.contains("5 plus 5")) {
            response = "5 plus 5 equals 10!";
        } else if (input.contains("10 + 10") || input.contains("10 plus 10")) {
            response = "10 plus 10 equals 20!";

        // ===== FALLBACK: Smart Answer with images =====
        } else {
            response = getSmartAnswer(input);
        }

        txtResult.setText(response);
        speak(response);
    }



    // Animation with Glide
    private void playAnimationForObject(String objectName, String action) {
        if (objectName.equalsIgnoreCase("butterfly")) {
            if (action.contains("flying")) {
                Glide.with(this).asGif().load(R.raw.butterfly_flying).into(imgPreview);
                speak("Wow! The butterfly is flying");
            } else { imgPreview.setImageResource(R.drawable.butterfly_flying); speak("This is a butterfly"); }
        }
        if (objectName.equalsIgnoreCase("cat")) {
            if (action.contains("running")) {
                Glide.with(this).asGif().load(R.raw.cat_running).into(imgPreview);
                speak("Look! The cat is running");
            } else { imgPreview.setImageResource(R.drawable.cat); speak("This is a cat"); }
        }
    }


    // Speak Function
    private void speak(String text) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    @Override
    public void onBackPressed() {
        super.onBackPressed();
        overridePendingTransition(R.anim.slide_in_left, R.anim.slide_out_right);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
    }
}
