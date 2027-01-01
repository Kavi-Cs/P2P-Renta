package com.example.p2prentalapp.ui;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.p2prentalapp.R;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class VerificationActivity extends AppCompatActivity {

    private MaterialCardView cardNationalId, cardPassport;
    private LinearLayout btnUploadFront, btnUploadBack;
    private ImageView ivFrontImage, ivBackImage;
    private MaterialButton btnContinue;

    private boolean isFrontImageUploading = true;
    private ActivityResultLauncher<String> galleryLauncher;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private Uri tempImageUri;
    private long lastClickTime = 0;
    // ML Kit Data Variables
    private String extractedIdNumber = "Not Detected";
    private String extractedName = "Not Detected";
    private String extractedAddress = "Not Detected";
    private static final Pattern OLD_NIC_PATTERN = Pattern.compile("\\b\\d{9}[VvXx]\\b");
    private static final Pattern NEW_NIC_PATTERN = Pattern.compile("\\b\\d{12}\\b");
    private static final Pattern VALID_NAME_CHARS = Pattern.compile("^[A-Za-z.'\\- ]+$");
    private static final Pattern REPEATED_CHAR_RUN = Pattern.compile("(.)\\1{2,}");
    private static final Pattern LONG_CONSONANT_RUN = Pattern.compile("(?i)[bcdfghjklmnpqrstvwxyz]{5,}");

    private static final String[] FRONT_NOISE_LABELS = {
            "date of birth", "sex", "male", "female", "signature",
            "identity card", "sri lanka", "national identity", "surname",
            "other names", "full name", "blood group", "buddhism", "islam",
            "hindu", "catholic", "christian", "religion", "profession", "job"
    };
    private static final String[] BACK_NOISE_LABELS = {
            "date of issue", "registration of persons", "persons act",
            "act, no", "act no", "no. 32 of 1968", "no 32 of 1968",
            "director general", "department", "commissioner", "issued under",
            "this card", "republic of sri lanka", "district", "division",
            "grama niladhari", "address"
    };
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verification);
        cardNationalId = findViewById(R.id.cardNationalId);
        cardPassport = findViewById(R.id.cardPassport);
        btnUploadFront = findViewById(R.id.btnUploadFront);
        btnUploadBack = findViewById(R.id.btnUploadBack);
        ivFrontImage = findViewById(R.id.ivFrontImage);
        ivBackImage = findViewById(R.id.ivBackImage);
        btnContinue = findViewById(R.id.btnContinue);
        cardNationalId.setOnClickListener(v -> selectCard(true));
        cardPassport.setOnClickListener(v -> selectCard(false));
        btnUploadFront.setOnClickListener(v -> {
            isFrontImageUploading = true;
            showImageSourceDialog();
        });
        btnUploadBack.setOnClickListener(v -> {
            isFrontImageUploading = false;
            showImageSourceDialog();
        });
        btnContinue.setOnClickListener(v -> {
            Intent intent = new Intent(VerificationActivity.this, VerifiedProfileActivity.class);
            intent.putExtra("IS_MY_PROFILE", true);
            intent.putExtra("EXTRA_NAME", extractedName);
            intent.putExtra("EXTRA_ID_NUM", extractedIdNumber);
            intent.putExtra("EXTRA_ADDRESS", extractedAddress);
            startActivity(intent);
            if (!isFinishing()) {
                finish();
            }
        });
        galleryLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        setImageToView(uri);
                        processImageWithMLKit(uri);
                    } else {
                        Toast.makeText(this, "No image selected", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                isSuccess -> {
                    if (isSuccess && tempImageUri != null) {
                        setImageToView(tempImageUri);
                        processImageWithMLKit(tempImageUri);
                    } else {
                        Toast.makeText(this, "Camera capture cancelled", Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
    private void processImageWithMLKit(Uri imageUri) {
        try {
            InputImage image = InputImage.fromFilePath(this, imageUri);
            TextRecognizer recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
            recognizer.process(image)
                    .addOnSuccessListener(visionText -> extractDetailsFromText(visionText.getText()))
                    .addOnFailureListener(e -> {
                        Toast.makeText(this, "Failed to scan text", Toast.LENGTH_SHORT).show();
                        Log.e("ML_KIT_ERROR", "Error: " + e.getMessage());
                    });
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    private void extractDetailsFromText(String rawText) {
        if (rawText == null || rawText.trim().isEmpty()) {
            Toast.makeText(this, "No text found in ID image!", Toast.LENGTH_SHORT).show();
            return;
        }
        String[] lines = rawText.split("\n");
        if (isFrontImageUploading) {
            extractFrontDetails(lines);
        } else {
            extractBackDetails(lines);
        }
    }
    private void extractFrontDetails(String[] lines) {
        boolean idFoundThisScan = false;
        String bestNameCandidate = null;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;

            // 1. ID Number check
            Matcher oldMatcher = OLD_NIC_PATTERN.matcher(line);
            Matcher newMatcher = NEW_NIC_PATTERN.matcher(line);
            if (oldMatcher.find()) {
                extractedIdNumber = oldMatcher.group().toUpperCase();
                idFoundThisScan = true;
                continue;
            } else if (newMatcher.find()) {
                extractedIdNumber = newMatcher.group();
                idFoundThisScan = true;
                continue;
            }
            if (containsAnyLabel(line, FRONT_NOISE_LABELS)) continue;
            if (isLikelyGarbageLine(line)) continue;
            if (line.matches(".*\\d.*")) continue;
            if (line.length() < 5) continue;
            String lettersOnly = line.replaceAll("[^A-Za-z]", "");
            if (lettersOnly.isEmpty()) continue;
            int upperCaseCount = 0;
            for (char c : lettersOnly.toCharArray()) {
                if (Character.isUpperCase(c)) upperCaseCount++;
            }
            double upperRatio = (double) upperCaseCount / lettersOnly.length();
            if (upperRatio >= 0.7) {
                if (bestNameCandidate == null) {
                    bestNameCandidate = line;
                }
            }
        }
        if (bestNameCandidate != null) {
            extractedName = bestNameCandidate;
        } else if ("Not Detected".equals(extractedName)) {
            extractedName = "Manual Entry Required";
        }
        if (idFoundThisScan) {
            Toast.makeText(this, "Front Side Scanned Successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "ID number not detected. Please retake.", Toast.LENGTH_SHORT).show();
        }
    }
    private void extractBackDetails(String[] lines) {
        StringBuilder addressBuilder = new StringBuilder();
        int validLineCount = 0;
        final int MAX_ADDRESS_LINES = 4;
        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty() || line.length() < 4) continue;
            if (containsAnyLabel(line, BACK_NOISE_LABELS)) continue;
            if (isLikelyGarbageLine(line)) continue;

            if (validLineCount < MAX_ADDRESS_LINES) {
                addressBuilder.append(line).append(", ");
                validLineCount++;
            }
        }
        String finalAddress = addressBuilder.toString().trim();
        if (finalAddress.endsWith(",")) {
            finalAddress = finalAddress.substring(0, finalAddress.length() - 1).trim();
        }

        if (!finalAddress.isEmpty()) {
            extractedAddress = finalAddress;
        } else if ("Not Detected".equals(extractedAddress)) {
            extractedAddress = "Manual Entry Required";
        }
        Toast.makeText(this, "Back Side Scanned!", Toast.LENGTH_SHORT).show();
    }
    private boolean containsAnyLabel(String line, String[] labels) {
        String lower = line.toLowerCase();
        for (String label : labels) {
            if (lower.contains(label)) return true;
        }
        return false;
    }
    private boolean isLikelyGarbageLine(String line) {
        String checkLine = line;
        // ML Kit Read letters
        if (checkLine.matches(".*[a-z][A-Z][a-z].*") || checkLine.matches(".*[A-Z][a-z][A-Z].*")) {
            return true;
        }
        if (!VALID_NAME_CHARS.matcher(checkLine).matches()) {
            String lettersOnly = checkLine.replaceAll("[^A-Za-z ]", "").trim();
            if (lettersOnly.length() < checkLine.trim().length() * 0.7) return true;
            checkLine = lettersOnly;
        }
        if (REPEATED_CHAR_RUN.matcher(checkLine).find()) return true;
        if (LONG_CONSONANT_RUN.matcher(checkLine).find()) return true;
        return isVowelRatioTooLow(checkLine);
    }
    private boolean isVowelRatioTooLow(String line) {
        String letters = line.replaceAll("[^A-Za-z]", "");
        if (letters.length() < 4) return false;

        int vowelCount = 0;
        for (char c : letters.toLowerCase().toCharArray()) {
            if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u') vowelCount++;
        }
        return ((double) vowelCount / letters.length()) < 0.2;
    }
    private void showImageSourceDialog() {
        BottomSheetDialog bottomSheetDialog = new BottomSheetDialog(this);
        View sheetView = getLayoutInflater().inflate(R.layout.dialog_image_picker, null);
        bottomSheetDialog.setContentView(sheetView);

        LinearLayout lnrCamera = sheetView.findViewById(R.id.lnrCamera);
        LinearLayout lnrGallery = sheetView.findViewById(R.id.lnrGallery);

        lnrCamera.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            tempImageUri = createImageUri();
            if (tempImageUri != null) cameraLauncher.launch(tempImageUri);
        });
        lnrGallery.setOnClickListener(v -> {
            bottomSheetDialog.dismiss();
            galleryLauncher.launch("image/*");
        });
        bottomSheetDialog.show();
    }
    private Uri createImageUri() {
        try {
            File imageFolder = new File(getCacheDir(), "images");
            if (!imageFolder.exists()) imageFolder.mkdirs();
            File file = new File(imageFolder, "captured_id_" + System.currentTimeMillis() + ".jpg");
            return FileProvider.getUriForFile(this, getApplicationContext().getPackageName() + ".fileprovider", file);
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    private void setImageToView(Uri imageUri) {
        if (isFrontImageUploading) {
            ivFrontImage.setImageURI(imageUri);
            ivFrontImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivFrontImage.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            ivFrontImage.getLayoutParams().height = LinearLayout.LayoutParams.MATCH_PARENT;
            ivFrontImage.requestLayout();
            btnUploadFront.setBackgroundResource(0);

            if(btnUploadFront.getChildCount() > 1 && btnUploadFront.getChildAt(1) instanceof TextView) {
                ((TextView) btnUploadFront.getChildAt(1)).setText("Front Uploaded");
            }
        } else {
            ivBackImage.setImageURI(imageUri);
            ivBackImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            ivBackImage.getLayoutParams().width = LinearLayout.LayoutParams.MATCH_PARENT;
            ivBackImage.getLayoutParams().height = LinearLayout.LayoutParams.MATCH_PARENT;
            ivBackImage.requestLayout();
            btnUploadBack.setBackgroundResource(0);

            if(btnUploadBack.getChildCount() > 1 && btnUploadBack.getChildAt(1) instanceof TextView) {
                ((TextView) btnUploadBack.getChildAt(1)).setText("Back Uploaded");
            }
        }
    }
    private void selectCard(boolean isNicSelected) {
        if (isNicSelected) {
            cardNationalId.setStrokeColor(Color.parseColor("#4F46E5"));
            cardNationalId.setStrokeWidth(5);
            cardNationalId.setCardBackgroundColor(Color.parseColor("#F5F3FF"));
            cardPassport.setStrokeColor(Color.parseColor("#E2E8F0"));
            cardPassport.setStrokeWidth(2);
            cardPassport.setCardBackgroundColor(Color.TRANSPARENT);
        } else {
            cardPassport.setStrokeColor(Color.parseColor("#4F46E5"));
            cardPassport.setStrokeWidth(5);
            cardPassport.setCardBackgroundColor(Color.parseColor("#F5F3FF"));
            cardNationalId.setStrokeColor(Color.parseColor("#E2E8F0"));
            cardNationalId.setStrokeWidth(2);
            cardNationalId.setCardBackgroundColor(Color.TRANSPARENT);
        }
    }
}