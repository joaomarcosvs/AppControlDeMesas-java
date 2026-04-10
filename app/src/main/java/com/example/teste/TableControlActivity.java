package com.example.teste;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.textfield.TextInputEditText;

import java.util.LinkedHashSet;
import java.util.Set;

public class TableControlActivity extends AppCompatActivity {
    private static final int TOTAL_TABLES = 9;

    private final LinearLayout[] tableLayouts = new LinearLayout[TOTAL_TABLES];
    private final Button[] reserveButtons = new Button[TOTAL_TABLES];
    private final Set<Integer> reservedTables = new LinkedHashSet<>();
    private final Set<Integer> pendingReservations = new LinkedHashSet<>();

    private TextInputEditText tableNumberEditText;
    private TextView pendingReservationsTextView;
    private int availableColor;
    private int reservedColor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_table_control);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        initReserveButtons();
        initActionButtons();
        loadTableColors();
        loadSavedTables();
        updateAllTableViews();
        updatePendingReservationsText();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTableColors();
        updateAllTableViews();
    }

    private void initViews() {
        int[] tableLayoutIds = {
                R.id.layout_table_1,
                R.id.layout_table_2,
                R.id.layout_table_3,
                R.id.layout_table_4,
                R.id.layout_table_5,
                R.id.layout_table_6,
                R.id.layout_table_7,
                R.id.layout_table_8,
                R.id.layout_table_9
        };

        int[] reserveButtonIds = {
                R.id.button_reserve_1,
                R.id.button_reserve_2,
                R.id.button_reserve_3,
                R.id.button_reserve_4,
                R.id.button_reserve_5,
                R.id.button_reserve_6,
                R.id.button_reserve_7,
                R.id.button_reserve_8,
                R.id.button_reserve_9
        };

        for (int i = 0; i < TOTAL_TABLES; i++) {
            tableLayouts[i] = findViewById(tableLayoutIds[i]);
            reserveButtons[i] = findViewById(reserveButtonIds[i]);
        }

        tableNumberEditText = findViewById(R.id.edit_table_number);
        pendingReservationsTextView = findViewById(R.id.text_pending_reservations);
    }

    private void initReserveButtons() {
        for (int i = 0; i < TOTAL_TABLES; i++) {
            final int tableNumber = i + 1;
            reserveButtons[i].setOnClickListener(view -> reserveTable(tableNumber));
        }
    }

    private void initActionButtons() {
        Button releaseButton = findViewById(R.id.button_release_table);
        Button saveButton = findViewById(R.id.button_save_operation);
        Button reserveAllButton = findViewById(R.id.button_reserve_all_tables);
        Button settingsButton = findViewById(R.id.button_settings);
        Button logoutButton = findViewById(R.id.button_logout);

        releaseButton.setOnClickListener(view -> releaseTable());
        saveButton.setOnClickListener(view -> saveOperations());
        reserveAllButton.setOnClickListener(view -> reserveAllTables());
        settingsButton.setOnClickListener(view -> openSettings());
        logoutButton.setOnClickListener(view -> logout());
    }

    private void reserveTable(int tableNumber) {
        if (reservedTables.contains(tableNumber)) {
            return;
        }

        reservedTables.add(tableNumber);
        pendingReservations.add(tableNumber);
        updateSingleTableView(tableNumber);
        updatePendingReservationsText();

        Toast.makeText(this, getString(R.string.message_table_reserved, tableNumber), Toast.LENGTH_SHORT).show();
    }

    private void reserveAllTables() {
        if (reservedTables.size() == TOTAL_TABLES) {
            Toast.makeText(this, R.string.message_all_tables_already_reserved, Toast.LENGTH_SHORT).show();
            return;
        }

        for (int tableNumber = 1; tableNumber <= TOTAL_TABLES; tableNumber++) {
            if (!reservedTables.contains(tableNumber)) {
                reservedTables.add(tableNumber);
                pendingReservations.add(tableNumber);
            }
        }

        updateAllTableViews();
        updatePendingReservationsText();
        Toast.makeText(this, R.string.message_all_tables_reserved, Toast.LENGTH_SHORT).show();
    }

    private void releaseTable() {
        String tableNumberText = tableNumberEditText.getText() != null
                ? tableNumberEditText.getText().toString().trim()
                : "";

        if (tableNumberText.isEmpty()) {
            Toast.makeText(this, R.string.message_fill_table_number, Toast.LENGTH_SHORT).show();
            return;
        }

        int tableNumber;
        try {
            tableNumber = Integer.parseInt(tableNumberText);
        } catch (NumberFormatException exception) {
            Toast.makeText(this, R.string.message_invalid_table_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (tableNumber < 1 || tableNumber > TOTAL_TABLES) {
            Toast.makeText(this, R.string.message_invalid_table_number, Toast.LENGTH_SHORT).show();
            return;
        }

        if (!reservedTables.contains(tableNumber)) {
            Toast.makeText(this, getString(R.string.message_table_available, tableNumber), Toast.LENGTH_SHORT).show();
            return;
        }

        reservedTables.remove(tableNumber);
        pendingReservations.remove(tableNumber);
        updateSingleTableView(tableNumber);
        updatePendingReservationsText();
        tableNumberEditText.setText("");

        Toast.makeText(this, getString(R.string.message_table_released, tableNumber), Toast.LENGTH_SHORT).show();
    }

    private void saveOperations() {
        RestaurantPreferences.saveReservedTables(this, reservedTables);
        pendingReservations.clear();
        updatePendingReservationsText();

        Toast.makeText(this, R.string.message_operations_saved, Toast.LENGTH_SHORT).show();
    }

    private void loadSavedTables() {
        reservedTables.clear();
        reservedTables.addAll(RestaurantPreferences.getReservedTables(this));
        pendingReservations.clear();
    }

    private void loadTableColors() {
        availableColor = RestaurantPreferences.getAvailableColor(this);
        reservedColor = RestaurantPreferences.getReservedColor(this);
    }

    private void openSettings() {
        startActivity(new Intent(this, SettingsActivity.class));
    }

    private void logout() {
        RestaurantPreferences.clearAll(this);
        reservedTables.clear();
        pendingReservations.clear();

        Toast.makeText(this, R.string.message_logout_success, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(this, MainActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private void updateAllTableViews() {
        for (int tableNumber = 1; tableNumber <= TOTAL_TABLES; tableNumber++) {
            updateSingleTableView(tableNumber);
        }
    }

    private void updateSingleTableView(int tableNumber) {
        int index = tableNumber - 1;
        boolean isReserved = reservedTables.contains(tableNumber);

        tableLayouts[index].setBackgroundColor(isReserved ? reservedColor : availableColor);
        reserveButtons[index].setEnabled(!isReserved);
    }

    private void updatePendingReservationsText() {
        if (pendingReservations.isEmpty()) {
            pendingReservationsTextView.setText(R.string.no_pending_reservations);
            return;
        }

        StringBuilder pendingText = new StringBuilder();

        for (Integer tableNumber : pendingReservations) {
            if (pendingText.length() > 0) {
                pendingText.append("\n");
            }

            pendingText.append(getString(R.string.pending_table_item, tableNumber));
        }

        pendingReservationsTextView.setText(pendingText.toString());
    }
}

