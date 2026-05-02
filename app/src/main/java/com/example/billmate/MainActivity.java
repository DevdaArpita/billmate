package com.example.billmate;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity {

    private EditText totalAmountInput, numPeopleInput, itemNameInput, itemAmountInput, personNameInput;
    private RadioGroup splitModeGroup;
    private RadioButton equalMode, unequalMode;
    private Button addPersonBtn, addItemBtn, nextStep1Btn, nextStep2Btn, resetBtn, shareBtn, addGroupBtn, logoutBtn;
    private com.google.android.material.bottomnavigation.BottomNavigationView bottomNavigation;
    private LinearLayout step1Container, step2Container, resultStepContainer, historyContainer, profileContainer;
    private LinearLayout peopleListContainer, itemsListContainer, resultContainer, historyListContainer;
    private LinearLayout peopleInputSection, itemsInputSection;
    private TextView totalResultText, step2Subtitle, profileName, profileEmail, defaultGroupText;
    private com.google.android.material.switchmaterial.SwitchMaterial themeSwitch;
    private View backBtn;

    private List<String> people = new ArrayList<>();
    private List<BillItem> items = new ArrayList<>();
    private int currentStep = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize all views in onCreate
        totalAmountInput = findViewById(R.id.total_amount_input);
        numPeopleInput = findViewById(R.id.num_people_input);
        splitModeGroup = findViewById(R.id.split_mode_group);
        equalMode = findViewById(R.id.equal_mode);
        unequalMode = findViewById(R.id.unequal_mode);
        addPersonBtn = findViewById(R.id.add_person_btn);
        addItemBtn = findViewById(R.id.add_item_btn);
        nextStep1Btn = findViewById(R.id.next_step1_btn);
        nextStep2Btn = findViewById(R.id.next_step2_btn);
        resetBtn = findViewById(R.id.reset_btn);
        shareBtn = findViewById(R.id.share_btn);
        bottomNavigation = findViewById(R.id.bottom_navigation);

        step1Container = findViewById(R.id.step1_container);
        step2Container = findViewById(R.id.step2_container);
        resultStepContainer = findViewById(R.id.result_step_container);
        historyContainer = findViewById(R.id.history_container);
        profileContainer = findViewById(R.id.profile_container);

        peopleInputSection = findViewById(R.id.people_input_section);
        itemsInputSection = findViewById(R.id.items_input_section);

        peopleListContainer = findViewById(R.id.people_list_container);
        itemsListContainer = findViewById(R.id.items_list_container);
        resultContainer = findViewById(R.id.result_container);
        historyListContainer = findViewById(R.id.history_list_container);

        totalResultText = findViewById(R.id.total_result_text);
        step2Subtitle = findViewById(R.id.step2_subtitle);
        backBtn = findViewById(R.id.back_btn);

        personNameInput = findViewById(R.id.person_name_input);
        itemNameInput = findViewById(R.id.item_name_input);
        itemAmountInput = findViewById(R.id.item_amount_input);

        profileName = findViewById(R.id.profile_name);
        profileEmail = findViewById(R.id.profile_email);
        defaultGroupText = findViewById(R.id.default_group_text);
        addGroupBtn = findViewById(R.id.add_group_btn);
        logoutBtn = findViewById(R.id.logout_btn);
        themeSwitch = findViewById(R.id.theme_switch);

        loadProfileData();
        loadHistory();

        // Navigation
        nextStep1Btn.setOnClickListener(v -> goToStep(2));
        nextStep2Btn.setOnClickListener(v -> {
            calculateSplit();
            goToStep(3);
        });
        resetBtn.setOnClickListener(v -> {
            resetApp();
            goToStep(1);
        });
        shareBtn.setOnClickListener(v -> shareResults());
        backBtn.setOnClickListener(v -> goToStep(currentStep - 1));

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                showSection("split");
                goToStep(1);
                return true;
            } else if (id == R.id.nav_history) {
                showSection("history");
                loadHistory();
                return true;
            } else if (id == R.id.nav_profile) {
                showSection("profile");
                return true;
            }
            return false;
        });

        addGroupBtn.setOnClickListener(v -> showAddGroupDialog());
        logoutBtn.setOnClickListener(v -> logout());
        themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
            } else {
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
            }
        });

        // Handle split mode change
        splitModeGroup.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.equal_mode) {
                numPeopleInput.setVisibility(View.VISIBLE);
                peopleInputSection.setVisibility(View.GONE);
                itemsInputSection.setVisibility(View.VISIBLE);
                step2Subtitle.setText("Step 2: Add Items (Optional)");
            } else {
                numPeopleInput.setVisibility(View.GONE);
                peopleInputSection.setVisibility(View.VISIBLE);
                itemsInputSection.setVisibility(View.VISIBLE);
                step2Subtitle.setText("Step 2: Add Friends & Items");
            }
        });

        // Add Person logic
        addPersonBtn.setOnClickListener(v -> {
            String name = personNameInput.getText().toString().trim();
            if (!name.isEmpty()) {
                people.add(name);
                addListViewItem(peopleListContainer, name);
                personNameInput.setText("");
            }
        });

        // Add Item logic
        addItemBtn.setOnClickListener(v -> {
            String name = itemNameInput.getText().toString().trim();
            String amountStr = itemAmountInput.getText().toString().trim();
            if (!name.isEmpty() && !amountStr.isEmpty()) {
                try {
                    double amount = Double.parseDouble(amountStr);
                    items.add(new BillItem(name, amount));
                    addListViewItem(itemsListContainer, name + ": ₹" + String.format(Locale.ENGLISH, "%.2f", amount));
                    itemNameInput.setText("");
                    itemAmountInput.setText("");
                } catch (NumberFormatException e) {
                    Toast.makeText(MainActivity.this, "Invalid amount", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showSection(String section) {
        step1Container.setVisibility(section.equals("split") && currentStep == 1 ? View.VISIBLE : View.GONE);
        step2Container.setVisibility(section.equals("split") && currentStep == 2 ? View.VISIBLE : View.GONE);
        resultStepContainer.setVisibility(section.equals("split") && currentStep == 3 ? View.VISIBLE : View.GONE);
        historyContainer.setVisibility(section.equals("history") ? View.VISIBLE : View.GONE);
        profileContainer.setVisibility(section.equals("profile") ? View.VISIBLE : View.GONE);
        backBtn.setVisibility(section.equals("split") && currentStep > 1 ? View.VISIBLE : View.GONE);
        findViewById(R.id.step_title).setVisibility(section.equals("split") ? View.VISIBLE : View.GONE);
    }

    private void loadProfileData() {
        SharedPreferences prefs = getSharedPreferences("BillMatePrefs", MODE_PRIVATE);
        String name = prefs.getString("user_name", "Arpita Devda");
        String email = prefs.getString("user_email", "arpitadevda06@gmail.com");
        String group = prefs.getString("default_group", "Family & Friends");

        profileName.setText(name);
        profileEmail.setText(email);
        defaultGroupText.setText(group);

        themeSwitch.setChecked(AppCompatDelegate.getDefaultNightMode() == AppCompatDelegate.MODE_NIGHT_YES);
    }

    private void showAddGroupDialog() {
        EditText input = new EditText(this);
        input.setHint("Group Name");
        new AlertDialog.Builder(this)
                .setTitle("Add New Group")
                .setView(input)
                .setPositiveButton("Add", (dialog, which) -> {
                    String group = input.getText().toString().trim();
                    if (!group.isEmpty()) {
                        SharedPreferences.Editor editor = getSharedPreferences("BillMatePrefs", MODE_PRIVATE).edit();
                        editor.putString("default_group", group);
                        editor.apply();
                        defaultGroupText.setText(group);
                        Toast.makeText(this, "Group added and set as default!", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void saveSplitToHistory(String title, double amount) {
        SharedPreferences prefs = getSharedPreferences("BillMatePrefs", MODE_PRIVATE);
        Set<String> history = prefs.getStringSet("history_set", new HashSet<>());
        Set<String> newHistory = new HashSet<>(history);

        String group = prefs.getString("default_group", "General");
        String entry = group + "|" + title + "|" + String.format(Locale.ENGLISH, "%.2f", amount) + "|" + System.currentTimeMillis();
        newHistory.add(entry);

        prefs.edit().putStringSet("history_set", newHistory).apply();
    }

    private void loadHistory() {
        historyListContainer.removeAllViews();
        SharedPreferences prefs = getSharedPreferences("BillMatePrefs", MODE_PRIVATE);
        Set<String> history = prefs.getStringSet("history_set", new HashSet<>());

        if (history.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("No history yet. Start splitting!");
            tv.setPadding(0, 32, 0, 0);
            tv.setGravity(android.view.Gravity.CENTER);
            historyListContainer.addView(tv);
            return;
        }

        for (String entry : history) {
            String[] parts = entry.split("\\|");
            if (parts.length >= 3) {
                String group = parts[0];
                String title = parts[1];
                String amount = parts[2];

                View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, null);
                TextView text1 = view.findViewById(android.R.id.text1);
                TextView text2 = view.findViewById(android.R.id.text2);

                text1.setText(group + ": " + title);
                text1.setTypeface(null, android.graphics.Typeface.BOLD);
                text2.setText("Total: ₹" + amount);
                text2.setTextColor(0xFF10B981);

                historyListContainer.addView(view);
            }
        }
    }

    private void goToStep(int step) {
        currentStep = step;
        showSection("split");
    }

    private void resetApp() {
        people.clear();
        items.clear();
        peopleListContainer.removeAllViews();
        itemsListContainer.removeAllViews();
        resultContainer.removeAllViews();
        totalAmountInput.setText("");
        numPeopleInput.setText("");
        personNameInput.setText("");
        itemNameInput.setText("");
        itemAmountInput.setText("");
    }

    private void addListViewItem(LinearLayout container, String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(32, 32, 32, 32);
        tv.setBackgroundResource(R.drawable.edit_text_bg);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 8, 0, 8);
        tv.setLayoutParams(params);
        container.addView(tv);
    }

    private void calculateSplit() {
        resultContainer.removeAllViews();
        double total = 0;
        String totalStr = totalAmountInput.getText().toString().trim();

        if (!totalStr.isEmpty()) {
            try {
                total = Double.parseDouble(totalStr);
            } catch (NumberFormatException e) {
                // Fallback to items sum
                for (BillItem item : items) total += item.amount;
            }
        } else {
            for (BillItem item : items) total += item.amount;
        }

        if (equalMode.isChecked()) {
            String numStr = numPeopleInput.getText().toString().trim();
            int count = numStr.isEmpty() ? 1 : Integer.parseInt(numStr);
            double perPerson = total / (count > 0 ? count : 1);
            for (int i = 1; i <= count; i++) {
                addResultView("Person " + i, perPerson);
            }
        } else {
            if (people.isEmpty()) {
                addResultView("No friends added", 0);
            } else {
                double perPerson = total / people.size();
                for (String person : people) {
                    addResultView(person, perPerson);
                }
            }
        }
        totalResultText.setText("Total: ₹" + String.format(Locale.ENGLISH, "%.2f", total));

        // Save to history
        String historyTitle = items.isEmpty() ? "Quick Split" : items.get(0).name;
        saveSplitToHistory(historyTitle, total);
    }

    private void addResultView(String name, double amount) {
        View view = getLayoutInflater().inflate(android.R.layout.simple_list_item_2, null);
        TextView text1 = view.findViewById(android.R.id.text1);
        TextView text2 = view.findViewById(android.R.id.text2);
        text1.setText(name);
        text1.setTypeface(null, android.graphics.Typeface.BOLD);
        text2.setText("Owes: ₹" + String.format(Locale.ENGLISH, "%.2f", amount));
        text2.setTextColor(0xFF4F46E5);
        resultContainer.addView(view);
    }

    private void shareResults() {
        StringBuilder sb = new StringBuilder();
        sb.append("💸 *BillMate Split Details* 💸\n\n");

        String totalStr = totalAmountInput.getText().toString().trim();
        sb.append("Total Bill: ₹").append(totalStr).append("\n\n");

        sb.append("Individual Shares:\n");

        // Get results from the container
        for (int i = 0; i < resultContainer.getChildCount(); i++) {
            View view = resultContainer.getChildAt(i);
            TextView text1 = view.findViewById(android.R.id.text1);
            TextView text2 = view.findViewById(android.R.id.text2);
            if (text1 != null && text2 != null) {
                sb.append("👤 ").append(text1.getText()).append(": ").append(text2.getText()).append("\n");
            }
        }

        sb.append("\nSplit using BillMate App! 🚀");

        android.content.Intent sendIntent = new android.content.Intent();
        sendIntent.setAction(android.content.Intent.ACTION_SEND);
        sendIntent.putExtra(android.content.Intent.EXTRA_TEXT, sb.toString());
        sendIntent.setType("text/plain");

        android.content.Intent shareIntent = android.content.Intent.createChooser(sendIntent, "Share Split via");
        startActivity(shareIntent);
    }
}

class BillItem {
    String name;
    double amount;
    BillItem(String name, double amount) {
        this.name = name;
        this.amount = amount;
    }
}
