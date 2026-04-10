package com.example.teste;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

public class SettingsActivity extends AppCompatActivity {
    private int[] colorOptions;
    private MaterialButton[] availableColorButtons;
    private MaterialButton[] reservedColorButtons;
    private int selectedAvailableColor;
    private int selectedReservedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_settings);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initColorOptions();
        initViews();
        loadSelections();
        setupColorButtons();
        updateColorButtons();

        MaterialButton saveButton = findViewById(R.id.button_save_settings);
        saveButton.setOnClickListener(view -> saveSettings());
    }

    private void initColorOptions() {
        colorOptions = new int[]{
                ContextCompat.getColor(this, R.color.option_red),
                ContextCompat.getColor(this, R.color.option_green),
                ContextCompat.getColor(this, R.color.option_blue),
                ContextCompat.getColor(this, R.color.option_orange),
                ContextCompat.getColor(this, R.color.option_pink),
                ContextCompat.getColor(this, R.color.option_purple)
        };
    }

    private void initViews() {
        availableColorButtons = new MaterialButton[]{
                findViewById(R.id.button_available_red),
                findViewById(R.id.button_available_green),
                findViewById(R.id.button_available_blue),
                findViewById(R.id.button_available_orange),
                findViewById(R.id.button_available_pink),
                findViewById(R.id.button_available_purple)
        };

        reservedColorButtons = new MaterialButton[]{
                findViewById(R.id.button_reserved_red),
                findViewById(R.id.button_reserved_green),
                findViewById(R.id.button_reserved_blue),
                findViewById(R.id.button_reserved_orange),
                findViewById(R.id.button_reserved_pink),
                findViewById(R.id.button_reserved_purple)
        };
    }

    private void loadSelections() {
        selectedAvailableColor = RestaurantPreferences.getAvailableColor(this);
        selectedReservedColor = RestaurantPreferences.getReservedColor(this);
    }

    private void setupColorButtons() {
        for (int i = 0; i < colorOptions.length; i++) {
            final int selectedColor = colorOptions[i];
            availableColorButtons[i].setOnClickListener(view -> selectAvailableColor(selectedColor));
            reservedColorButtons[i].setOnClickListener(view -> selectReservedColor(selectedColor));
        }
    }

    private void selectAvailableColor(int color) {
        if (color == selectedReservedColor) {
            Toast.makeText(this, R.string.settings_color_conflict, Toast.LENGTH_SHORT).show();
            return;
        }

        selectedAvailableColor = color;
        updateColorButtons();
    }

    private void selectReservedColor(int color) {
        if (color == selectedAvailableColor) {
            Toast.makeText(this, R.string.settings_color_conflict, Toast.LENGTH_SHORT).show();
            return;
        }

        selectedReservedColor = color;
        updateColorButtons();
    }

    private void updateColorButtons() {
        updateButtonGroup(availableColorButtons, selectedAvailableColor);
        updateButtonGroup(reservedColorButtons, selectedReservedColor);
    }

    private void updateButtonGroup(MaterialButton[] buttons, int selectedColor) {
        int blackColor = ContextCompat.getColor(this, R.color.black);

        for (int i = 0; i < buttons.length; i++) {
            MaterialButton button = buttons[i];
            int color = colorOptions[i];
            boolean isSelected = color == selectedColor;

            button.setCornerRadius(button.getLayoutParams().height / 2);
            button.setBackgroundTintList(ColorStateList.valueOf(color));
            button.setStrokeColor(ColorStateList.valueOf(blackColor));
            button.setStrokeWidth(isSelected ? 4 : 1);
            button.setAlpha(isSelected ? 1f : 0.75f);
            button.setScaleX(isSelected ? 1.08f : 1f);
            button.setScaleY(isSelected ? 1.08f : 1f);
        }
    }

    private void saveSettings() {
        if (selectedAvailableColor == selectedReservedColor) {
            Toast.makeText(this, R.string.settings_color_conflict, Toast.LENGTH_SHORT).show();
            return;
        }

        RestaurantPreferences.saveTableColors(this, selectedAvailableColor, selectedReservedColor);
        Toast.makeText(this, R.string.settings_saved, Toast.LENGTH_SHORT).show();
        finish();
    }
}

