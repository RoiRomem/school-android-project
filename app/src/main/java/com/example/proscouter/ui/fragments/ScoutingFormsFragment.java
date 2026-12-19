package com.example.proscouter.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.NavTab;
import com.example.proscouter.R;
import com.example.proscouter.models.CustomForm;
import com.example.proscouter.models.FormField;
import com.example.proscouter.repositories.ScoutingRepository;
import com.example.proscouter.repositories.TeamRepository;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ScoutingFormsFragment extends Fragment {

    private static final String[] SECTIONS = {"auto", "teleop", "endgame"};
    private static final String[] SECTION_TITLES = {"Autonomous", "Teleop", "Endgame"};
    private static final String[] SECTION_HINTS = {
            "Tap + or − for each observed game piece.",
            "Tap + or − for each observed game piece.",
            "Record the robot’s final result."
    };

    private CustomForm activeForm;
    private final Map<String, Object> fieldValues = new HashMap<>();

    private TabLayout tabLayoutStage;
    private TextView tvStageTitle;
    private TextView tvStageHint;
    private LinearLayout llDynamicFields;
    private TextView tvMatchSummary;
    private TextView tvDraftStatus;
    private MaterialButton btnNextOrSubmit;

    private int currentTabIndex = 0;

    public ScoutingFormsFragment() {
        super(R.layout.fragment_scouting_forms);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        activeForm = buildDefaultDemoForm();

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToTab(NavTab.HOME);
                }
            });
        }

        tabLayoutStage = view.findViewById(R.id.tabLayoutStage);
        tvStageTitle = view.findViewById(R.id.tvStageTitle);
        tvStageHint = view.findViewById(R.id.tvStageHint);
        llDynamicFields = view.findViewById(R.id.llDynamicFields);
        tvMatchSummary = view.findViewById(R.id.tvMatchSummary);
        tvDraftStatus = view.findViewById(R.id.tvDraftStatus);
        btnNextOrSubmit = view.findViewById(R.id.btnNextOrSubmit);
        MaterialButton btnSaveDraft = view.findViewById(R.id.btnSaveDraft);

        tabLayoutStage.addTab(tabLayoutStage.newTab().setText("Autonomous"));
        tabLayoutStage.addTab(tabLayoutStage.newTab().setText("Teleop"));
        tabLayoutStage.addTab(tabLayoutStage.newTab().setText("Endgame"));

        tabLayoutStage.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(@NonNull TabLayout.Tab tab) {
                currentTabIndex = tab.getPosition();
                renderCurrentSection();
            }

            @Override
            public void onTabUnselected(@NonNull TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(@NonNull TabLayout.Tab tab) {}
        });

        btnSaveDraft.setOnClickListener(v -> {
            tvDraftStatus.setText("Draft saved · All stages kept together");
            Toast.makeText(requireContext(), "Draft saved locally", Toast.LENGTH_SHORT).show();
        });

        btnNextOrSubmit.setOnClickListener(v -> {
            if (currentTabIndex < SECTIONS.length - 1) {
                TabLayout.Tab nextTab = tabLayoutStage.getTabAt(currentTabIndex + 1);
                if (nextTab != null) {
                    nextTab.select();
                }
            } else {
                submitMatch();
            }
        });

        renderCurrentSection();
        loadTeamCustomForm();
    }

    private void loadTeamCustomForm() {
        TeamRepository teamRepo = new TeamRepository();
        Task<DocumentSnapshot> profileTask = teamRepo.getCurrentUserProfile();
        if (profileTask == null) return;

        profileTask.addOnSuccessListener(userDoc -> {
            if (!isAdded()) return;
            Long teamNumber = userDoc.getLong("teamNumber");
            if (teamNumber == null) return;

            new ScoutingRepository()
                    .getCustomForms(teamNumber.intValue())
                    .addOnSuccessListener(snapshot -> {
                        if (!isAdded() || snapshot == null || snapshot.isEmpty()) return;
                        DocumentSnapshot chosen = null;
                        for (DocumentSnapshot doc : snapshot.getDocuments()) {
                            if ("active_form".equals(doc.getId())) {
                                chosen = doc;
                                break;
                            }
                        }
                        if (chosen == null) {
                            chosen = snapshot.getDocuments().get(0);
                        }
                        CustomForm customForm = chosen.toObject(CustomForm.class);
                        if (customForm != null && customForm.getFields() != null && !customForm.getFields().isEmpty()) {
                            activeForm = customForm;
                            renderCurrentSection();
                        }
                    });
        });
    }

    private void renderCurrentSection() {
        String section = SECTIONS[currentTabIndex];
        tvStageTitle.setText(SECTION_TITLES[currentTabIndex]);
        tvStageHint.setText(SECTION_HINTS[currentTabIndex]);

        llDynamicFields.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(requireContext());

        for (FormField field : activeForm.getFields()) {
            if (!section.equalsIgnoreCase(field.getSection())) {
                continue;
            }
            String type = field.getType() != null ? field.getType().toLowerCase() : "text";
            switch (type) {
                case "counter":
                    inflateCounterField(inflater, field);
                    break;
                case "toggle":
                case "checkbox":
                    inflateToggleField(inflater, field);
                    break;
                case "choice":
                case "radio":
                case "dropdown":
                    inflateChoiceField(inflater, field);
                    break;
                case "text":
                default:
                    inflateTextField(inflater, field);
                    break;
            }
        }

        if (currentTabIndex == SECTIONS.length - 1) {
            btnNextOrSubmit.setText("Submit match");
            tvMatchSummary.setVisibility(View.VISIBLE);
            updateMatchSummary();
        } else {
            btnNextOrSubmit.setText("Next: " + SECTION_TITLES[currentTabIndex + 1]);
            tvMatchSummary.setVisibility(View.GONE);
        }
    }

    private void inflateCounterField(LayoutInflater inflater, FormField field) {
        View row = inflater.inflate(R.layout.item_form_counter, llDynamicFields, false);
        TextView tvLabel = row.findViewById(R.id.tvFieldLabel);
        TextView tvValue = row.findViewById(R.id.tvCounterValue);
        MaterialButton btnDec = row.findViewById(R.id.btnDecrement);
        MaterialButton btnInc = row.findViewById(R.id.btnIncrement);

        tvLabel.setText(field.getLabel());
        int currentVal = getIntValue(field.getFieldId());
        tvValue.setText(String.valueOf(currentVal));

        btnDec.setOnClickListener(v -> {
            int val = Math.max(0, getIntValue(field.getFieldId()) - 1);
            fieldValues.put(field.getFieldId(), val);
            tvValue.setText(String.valueOf(val));
            updateMatchSummary();
        });

        btnInc.setOnClickListener(v -> {
            int val = getIntValue(field.getFieldId()) + 1;
            fieldValues.put(field.getFieldId(), val);
            tvValue.setText(String.valueOf(val));
            updateMatchSummary();
        });

        llDynamicFields.addView(row);
    }

    private void inflateToggleField(LayoutInflater inflater, FormField field) {
        View row = inflater.inflate(R.layout.item_form_toggle, llDynamicFields, false);
        TextView tvLabel = row.findViewById(R.id.tvFieldLabel);
        MaterialSwitch switchVal = row.findViewById(R.id.switchValue);

        tvLabel.setText(field.getLabel());
        switchVal.setChecked(getBooleanValue(field.getFieldId()));
        switchVal.setOnCheckedChangeListener((buttonView, isChecked) ->
                fieldValues.put(field.getFieldId(), isChecked));

        llDynamicFields.addView(row);
    }

    private void inflateChoiceField(LayoutInflater inflater, FormField field) {
        List<String> options = field.getOptions();
        if (options == null || options.isEmpty()) return;

        String selected = getStringValue(field.getFieldId());
        if (selected.isEmpty()) {
            selected = options.get(0);
            fieldValues.put(field.getFieldId(), selected);
        }

        List<MaterialCardView> cards = new ArrayList<>();
        List<RadioButton> radios = new ArrayList<>();

        for (String option : options) {
            View row = inflater.inflate(R.layout.item_form_choice, llDynamicFields, false);
            MaterialCardView card = row.findViewById(R.id.cardChoice);
            RadioButton rb = row.findViewById(R.id.rbChoice);
            TextView tvChoice = row.findViewById(R.id.tvChoiceLabel);

            tvChoice.setText(option);
            boolean isSelected = option.equals(selected);
            applyChoiceStyle(card, rb, isSelected);

            card.setOnClickListener(v -> {
                fieldValues.put(field.getFieldId(), option);
                for (int i = 0; i < cards.size(); i++) {
                    applyChoiceStyle(cards.get(i), radios.get(i), options.get(i).equals(option));
                }
                updateMatchSummary();
            });

            cards.add(card);
            radios.add(rb);
            llDynamicFields.addView(row);
        }
    }

    private void applyChoiceStyle(MaterialCardView card, RadioButton rb, boolean isSelected) {
        rb.setChecked(isSelected);
        int strokeColor = ContextCompat.getColor(requireContext(),
                isSelected ? R.color.brand_primary : R.color.nav_item_border_unselected);
        int bgColor = ContextCompat.getColor(requireContext(),
                isSelected ? R.color.nav_item_bg_selected : R.color.surface_background);
        card.setStrokeColor(strokeColor);
        card.setCardBackgroundColor(bgColor);
    }

    private void inflateTextField(LayoutInflater inflater, FormField field) {
        View row = inflater.inflate(R.layout.item_form_text, llDynamicFields, false);
        TextView tvLabel = row.findViewById(R.id.tvFieldLabel);
        TextInputEditText etValue = row.findViewById(R.id.etTextValue);

        tvLabel.setText(field.getLabel());
        etValue.setText(getStringValue(field.getFieldId()));
        etValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                fieldValues.put(field.getFieldId(), s != null ? s.toString() : "");
            }
        });

        llDynamicFields.addView(row);
    }

    private void updateMatchSummary() {
        int autoScored = getIntValue("auto_scored");
        int teleopScored = getIntValue("teleop_scored");
        String endgameStatus = getStringValue("endgame_result");
        if (endgameStatus.isEmpty()) endgameStatus = "None";
        tvMatchSummary.setText("Match summary · Auto " + autoScored + " / Teleop " + teleopScored + " / " + endgameStatus);
    }

    private void submitMatch() {
        tvDraftStatus.setText("Submitted · Queued for team sync");
        Toast.makeText(requireContext(), "Match scouting entry submitted", Toast.LENGTH_SHORT).show();
    }

    private int getIntValue(String key) {
        Object val = fieldValues.get(key);
        return val instanceof Integer ? (Integer) val : 0;
    }

    private boolean getBooleanValue(String key) {
        Object val = fieldValues.get(key);
        return val instanceof Boolean && (Boolean) val;
    }

    private String getStringValue(String key) {
        Object val = fieldValues.get(key);
        return val instanceof String ? (String) val : "";
    }

    /**
     * Default template matching the user's scouting design.
     * Can be replaced with any user-created CustomForm loaded from Firestore.
     */
    private CustomForm buildDefaultDemoForm() {
        List<FormField> fields = new ArrayList<>();
        // Autonomous
        fields.add(new FormField("auto_scored", "Scored", "counter", "auto", false, null));
        fields.add(new FormField("auto_missed", "Missed", "counter", "auto", false, null));
        fields.add(new FormField("auto_left_zone", "Left starting zone", "toggle", "auto", false, null));
        fields.add(new FormField("auto_notes", "Notes (optional)", "text", "auto", false, null));

        // Teleop
        fields.add(new FormField("teleop_scored", "Scored", "counter", "teleop", false, null));
        fields.add(new FormField("teleop_missed", "Missed", "counter", "teleop", false, null));
        fields.add(new FormField("teleop_defense", "Played defense", "toggle", "teleop", false, null));
        fields.add(new FormField("teleop_disabled", "Robot disabled", "toggle", "teleop", false, null));
        fields.add(new FormField("teleop_notes", "Notes (optional)", "text", "teleop", false, null));

        // Endgame
        fields.add(new FormField("endgame_result", "Final result", "choice", "endgame", true,
                Arrays.asList("Climbed", "Parked", "None")));
        fields.add(new FormField("endgame_notes", "Notes (optional)", "text", "endgame", false, null));

        return new CustomForm("default_demo", "Standard FRC Match Form", fields);
    }
}
