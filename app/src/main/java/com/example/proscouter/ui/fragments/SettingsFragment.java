package com.example.proscouter.ui.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.NavTab;
import com.example.proscouter.R;
import com.example.proscouter.activities.authentication.AuthActivity;
import com.example.proscouter.firebase.fbconst;
import com.example.proscouter.repositories.ActiveEventStore;
import com.example.proscouter.tbaapi.TbaApiAccessService;
import com.example.proscouter.tbaapi.types.TbaEvent;

import java.util.Calendar;
import java.util.Comparator;
import java.util.List;

public class SettingsFragment extends Fragment {

    private ActiveEventStore eventStore;
    private TextView tvActiveEventSubtitle;

    public SettingsFragment() {
        super(R.layout.fragment_settings);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        eventStore = new ActiveEventStore(requireContext());
        tvActiveEventSubtitle = view.findViewById(R.id.tvActiveEventSubtitle);
        updateActiveEventSubtitle();

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToTab(NavTab.HOME);
                }
            });
        }

        View rowActiveEvent = view.findViewById(R.id.rowActiveEvent);
        if (rowActiveEvent != null) {
            rowActiveEvent.setOnClickListener(v -> showYearPickerDialog());
        }

        Button btnSignout = view.findViewById(R.id.btSignout);
        if (btnSignout != null) {
            btnSignout.setOnClickListener(v -> {
                fbconst.auth.signOut();
                Intent intent = new Intent(requireContext(), AuthActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            });
        }
    }

    private void updateActiveEventSubtitle() {
        if (tvActiveEventSubtitle == null) return;
        String name = eventStore.getEventName();
        int year = eventStore.getEventYear();
        tvActiveEventSubtitle.setText(name + " · " + year);
    }

    private void showYearPickerDialog() {
        int currentYear = Calendar.getInstance().get(Calendar.YEAR);
        int firstFrcYear = 1992;
        int count = currentYear - firstFrcYear + 1;
        String[] years = new String[count];
        for (int i = 0; i < count; i++) {
            years[i] = String.valueOf(currentYear - i);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Select FRC Season Year")
                .setItems(years, (dialog, which) -> {
                    int selectedYear = currentYear - which;
                    fetchAndShowEventsForYear(selectedYear);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void fetchAndShowEventsForYear(int year) {
        Toast.makeText(requireContext(), "Loading " + year + " events...", Toast.LENGTH_SHORT).show();
        TbaApiAccessService.getInstance().fetchEventsSimple(year, events -> {
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> showEventPickerDialog(year, events));
        });
    }

    private void showEventPickerDialog(int year, List<TbaEvent> events) {
        if (events == null || events.isEmpty()) {
            Toast.makeText(requireContext(), "No events found for " + year, Toast.LENGTH_SHORT).show();
            return;
        }
        events.sort(Comparator.comparing(e -> e.getName() != null ? e.getName() : ""));
        String[] labels = new String[events.size()];
        for (int i = 0; i < events.size(); i++) {
            TbaEvent e = events.get(i);
            labels[i] = e.getName() != null ? e.getName() : e.getKey();
        }

        new AlertDialog.Builder(requireContext())
                .setTitle("Select " + year + " Event")
                .setItems(labels, (dialog, which) -> {
                    TbaEvent selected = events.get(which);
                    String location = formatLocation(selected);
                    eventStore.setActiveEvent(
                            selected.getKey(),
                            selected.getName() != null ? selected.getName() : selected.getKey(),
                            location,
                            year
                    );
                    updateActiveEventSubtitle();
                    Toast.makeText(requireContext(), "Active event updated", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private String formatLocation(TbaEvent event) {
        String city = event.getCity();
        String state = event.getStateProv();
        if (city != null && !city.isEmpty() && state != null && !state.isEmpty()) {
            return city + ", " + state;
        }
        if (city != null && !city.isEmpty()) return city;
        if (event.getCountry() != null) return event.getCountry();
        return "";
    }
}
