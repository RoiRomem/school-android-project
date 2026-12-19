package com.example.proscouter.ui.fragments;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.proscouter.R;
import com.example.proscouter.models.CustomForm;
import com.example.proscouter.models.FormField;
import com.example.proscouter.repositories.ScoutingRepository;
import com.example.proscouter.repositories.TeamRepository;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

public class CreateFormFragment extends Fragment {

    private static final String[] SECTIONS = {"auto", "teleop", "endgame"};

    private final List<FormField> allFields = new ArrayList<>();
    private int currentTabIndex = 0;

    private TextInputEditText etFormName;
    private TextView tvFieldsCount;
    private LinearLayout llBuilderFields;

    public CreateFormFragment() {
        super(R.layout.fragment_create_form);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> getParentFragmentManager().popBackStack());
        }

        etFormName = view.findViewById(R.id.etFormName);
        tvFieldsCount = view.findViewById(R.id.tvFieldsCount);
        llBuilderFields = view.findViewById(R.id.llBuilderFields);

        TabLayout tabLayoutStage = view.findViewById(R.id.tabLayoutStage);
        tabLayoutStage.addTab(tabLayoutStage.newTab().setText("Autonomous"));
        tabLayoutStage.addTab(tabLayoutStage.newTab().setText("Teleop"));
        tabLayoutStage.addTab(tabLayoutStage.newTab().setText("Endgame"));
        tabLayoutStage.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(@NonNull TabLayout.Tab tab) {
                currentTabIndex = tab.getPosition();
                renderFields();
            }

            @Override
            public void onTabUnselected(@NonNull TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(@NonNull TabLayout.Tab tab) {}
        });

        view.findViewById(R.id.btnAddInteger).setOnClickListener(v -> promptAddField("counter", "New integer field"));
        view.findViewById(R.id.btnAddBoolean).setOnClickListener(v -> promptAddField("toggle", "New boolean field"));
        view.findViewById(R.id.btnAddRating).setOnClickListener(v -> promptAddField("rating", "Driver skill"));
        view.findViewById(R.id.btnAddString).setOnClickListener(v -> promptAddField("text", "Scout notes"));
        view.findViewById(R.id.btnAddEnum).setOnClickListener(v -> promptAddField("choice", "Final result"));

        MaterialButton btnSaveForm = view.findViewById(R.id.btnSaveForm);
        btnSaveForm.setOnClickListener(v -> saveForm());

        seedDemoFields();
        renderFields();
    }

    private void seedDemoFields() {
        allFields.clear();
        allFields.add(new FormField("f1", "Game pieces scored", "counter", "auto", false, null));
        allFields.add(new FormField("f2", "Left starting zone", "toggle", "auto", false, null));
        allFields.add(new FormField("f3", "Game pieces scored", "counter", "teleop", false, null));
        allFields.add(new FormField("f4", "Driver skill", "rating", "teleop", false, null));
        allFields.add(new FormField("f5", "Final result", "choice", "endgame", true, Arrays.asList("Climbed", "Parked", "None")));
        allFields.add(new FormField("f6", "Scout notes", "text", "endgame", false, null));
    }

    private void promptAddField(String type, String defaultLabel) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(20);
        container.setPadding(pad, dpToPx(12), pad, 0);

        EditText inputLabel = new EditText(requireContext());
        inputLabel.setHint("Field label");
        inputLabel.setText(defaultLabel);
        inputLabel.setSelection(defaultLabel.length());
        container.addView(inputLabel);

        final EditText inputOptions;
        if ("choice".equals(type)) {
            inputOptions = new EditText(requireContext());
            inputOptions.setHint("Options (comma-separated, e.g. Climbed, Parked, None)");
            inputOptions.setText("Climbed, Parked, None");
            container.addView(inputOptions);
        } else {
            inputOptions = null;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Add " + type + " field")
                .setView(container)
                .setPositiveButton("Add", (dialog, which) -> {
                    String label = inputLabel.getText().toString().trim();
                    if (label.isEmpty()) label = defaultLabel;
                    List<String> options = null;
                    if ("choice".equals(type) && inputOptions != null) {
                        options = parseOptions(inputOptions.getText().toString());
                        if (options.isEmpty()) {
                            Toast.makeText(requireContext(), "Enter at least one option", Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    allFields.add(new FormField(
                            UUID.randomUUID().toString(),
                            label,
                            type,
                            SECTIONS[currentTabIndex],
                            false,
                            options
                    ));
                    renderFields();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void promptEditField(FormField field) {
        LinearLayout container = new LinearLayout(requireContext());
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(20);
        container.setPadding(pad, dpToPx(12), pad, 0);

        EditText inputLabel = new EditText(requireContext());
        inputLabel.setHint("Field label");
        inputLabel.setText(field.getLabel());
        inputLabel.setSelection(field.getLabel().length());
        container.addView(inputLabel);

        final EditText inputOptions;
        if ("choice".equalsIgnoreCase(field.getType())) {
            inputOptions = new EditText(requireContext());
            inputOptions.setHint("Options (comma-separated)");
            if (field.getOptions() != null && !field.getOptions().isEmpty()) {
                inputOptions.setText(String.join(", ", field.getOptions()));
            }
            container.addView(inputOptions);
        } else {
            inputOptions = null;
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Edit field")
                .setView(container)
                .setPositiveButton("Save", (dialog, which) -> {
                    String updated = inputLabel.getText().toString().trim();
                    if (!updated.isEmpty()) {
                        field.setLabel(updated);
                    }
                    if ("choice".equalsIgnoreCase(field.getType()) && inputOptions != null) {
                        List<String> parsed = parseOptions(inputOptions.getText().toString());
                        if (!parsed.isEmpty()) {
                            field.setOptions(parsed);
                        }
                    }
                    renderFields();
                })
                .setNeutralButton("Delete", (dialog, which) -> {
                    allFields.remove(field);
                    renderFields();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private List<String> parseOptions(String raw) {
        List<String> result = new ArrayList<>();
        if (raw == null) return result;
        for (String part : raw.split(",")) {
            String trimmed = part.trim();
            if (!trimmed.isEmpty()) {
                result.add(trimmed);
            }
        }
        return result;
    }

    private void renderFields() {
        String section = SECTIONS[currentTabIndex];
        llBuilderFields.removeAllViews();

        int count = 0;
        for (FormField field : allFields) {
            if (!section.equalsIgnoreCase(field.getSection())) {
                continue;
            }
            count++;

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            int padV = dpToPx(14);
            row.setPadding(0, padV, 0, padV);

            LinearLayout textCol = new LinearLayout(requireContext());
            textCol.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams textLp = new LinearLayout.LayoutParams(
                    0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            textCol.setLayoutParams(textLp);

            TextView tvTitle = new TextView(requireContext());
            tvTitle.setText(field.getLabel());
            tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
            tvTitle.setTextSize(16f);

            TextView tvMeta = new TextView(requireContext());
            tvMeta.setText(formatTypeLabel(field.getType()));
            tvMeta.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
            tvMeta.setTextSize(13f);

            textCol.addView(tvTitle);
            textCol.addView(tvMeta);

            ImageButton btnEdit = new ImageButton(requireContext());
            btnEdit.setImageResource(R.drawable.ic_edit);
            btnEdit.setColorFilter(ContextCompat.getColor(requireContext(), R.color.brand_primary));
            btnEdit.setBackgroundResource(android.R.color.transparent);
            btnEdit.setOnClickListener(v -> promptEditField(field));

            row.addView(textCol);
            row.addView(btnEdit);
            llBuilderFields.addView(row);

            View divider = new View(requireContext());
            divider.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1)));
            divider.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.divider_subtle));
            llBuilderFields.addView(divider);
        }

        tvFieldsCount.setText("Fields · " + count);
    }

    private String formatTypeLabel(String type) {
        if (type == null) return "Text";
        switch (type.toLowerCase()) {
            case "counter": return "Integer · Min 0 · Step 1";
            case "toggle": return "Boolean · Default No";
            case "rating": return "Rating · Scale 1–5";
            case "choice": return "Enum · Single choice";
            case "text":
            default: return "String · Max 200 characters";
        }
    }

    private static final String ACTIVE_FORM_ID = "active_form";

    private void saveForm() {
        String name = etFormName.getText() != null ? etFormName.getText().toString().trim() : "";
        if (name.isEmpty()) {
            etFormName.setError("Form name is required");
            return;
        }
        if (allFields.isEmpty()) {
            Toast.makeText(requireContext(), "Add at least one field first", Toast.LENGTH_SHORT).show();
            return;
        }

        CustomForm form = new CustomForm(ACTIVE_FORM_ID, name, new ArrayList<>(allFields));

        TeamRepository teamRepo = new TeamRepository();
        Task<DocumentSnapshot> profileTask = teamRepo.getCurrentUserProfile();
        if (profileTask == null) {
            Toast.makeText(requireContext(), "You must be signed in to save a form", Toast.LENGTH_SHORT).show();
            return;
        }

        profileTask.addOnSuccessListener(userDoc -> {
            if (!isAdded()) return;
            Long teamNumber = userDoc.getLong("teamNumber");
            if (teamNumber == null) {
                Toast.makeText(requireContext(), "No team assigned to your account", Toast.LENGTH_SHORT).show();
                return;
            }
            new ScoutingRepository()
                    .saveCustomForm(teamNumber.intValue(), form)
                    .addOnSuccessListener(aVoid -> {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(),
                                "Saved \"" + form.getFormName() + "\" for Team " + teamNumber,
                                Toast.LENGTH_SHORT).show();
                        getParentFragmentManager().popBackStack();
                    })
                    .addOnFailureListener(e -> {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(),
                                "Failed to save form: " + e.getMessage(),
                                Toast.LENGTH_SHORT).show();
                    });
        }).addOnFailureListener(e -> {
            if (!isAdded()) return;
            Toast.makeText(requireContext(),
                    "Failed to load team profile: " + e.getMessage(),
                    Toast.LENGTH_SHORT).show();
        });
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
