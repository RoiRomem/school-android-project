package com.example.proscouter.ui.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.proscouter.MainActivity;
import com.example.proscouter.NavTab;
import com.example.proscouter.R;
import com.example.proscouter.repositories.ActiveEventStore;
import com.example.proscouter.tbaapi.TbaApiAccessService;
import com.example.proscouter.tbaapi.types.TbaEvent;
import com.example.proscouter.tbaapi.types.TbaMatch;
import com.example.proscouter.tbaapi.types.TbaTeam;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class TbaDataFragment extends Fragment {

    private static final int TAB_EVENTS = 0;
    private static final int TAB_TEAMS = 1;
    private static final int TAB_MATCHES = 2;

    private ActiveEventStore eventStore;
    private TextView tvEventName;
    private TextView tvEventLocation;
    private TextView tvResultsCount;
    private EditText etSearch;
    private LinearLayout llTbaList;

    private int currentTab = TAB_TEAMS;
    private String lastLoadedEventKey = "";
    private int lastLoadedYear = -1;

    private List<TbaEvent> cachedEvents = new ArrayList<>();
    private List<TbaTeam> cachedTeams = new ArrayList<>();
    private List<TbaMatch> cachedMatches = new ArrayList<>();

    public TbaDataFragment() {
        super(R.layout.fragment_tba_data);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        eventStore = new ActiveEventStore(requireContext());

        ImageButton btnBack = view.findViewById(R.id.btnBack);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToTab(NavTab.HOME);
                }
            });
        }

        View cardActiveEvent = view.findViewById(R.id.cardActiveEvent);
        if (cardActiveEvent != null) {
            cardActiveEvent.setOnClickListener(v -> {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).navigateToTab(NavTab.SETTINGS);
                }
            });
        }

        tvEventName = view.findViewById(R.id.tvEventName);
        tvEventLocation = view.findViewById(R.id.tvEventLocation);
        tvResultsCount = view.findViewById(R.id.tvResultsCount);
        etSearch = view.findViewById(R.id.etSearch);
        llTbaList = view.findViewById(R.id.llTbaList);

        TabLayout tabLayout = view.findViewById(R.id.tabLayoutTba);
        tabLayout.addTab(tabLayout.newTab().setText("Events"));
        TabLayout.Tab teamsTab = tabLayout.newTab().setText("Teams");
        tabLayout.addTab(teamsTab);
        tabLayout.addTab(tabLayout.newTab().setText("Matches"));
        teamsTab.select();

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(@NonNull TabLayout.Tab tab) {
                currentTab = tab.getPosition();
                updateSearchHint();
                renderList();
            }

            @Override
            public void onTabUnselected(@NonNull TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(@NonNull TabLayout.Tab tab) {}
        });

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                renderList();
            }
        });

        refreshIfEventChanged();
    }

    @Override
    public void onHiddenChanged(boolean hidden) {
        super.onHiddenChanged(hidden);
        if (!hidden && isAdded()) {
            refreshIfEventChanged();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isAdded() && !isHidden()) {
            refreshIfEventChanged();
        }
    }

    private void refreshIfEventChanged() {
        String eventKey = eventStore.getEventKey();
        int year = eventStore.getEventYear();
        String name = eventStore.getEventName();
        String location = eventStore.getEventLocation();

        tvEventName.setText(name);
        tvEventLocation.setText(location.isEmpty() ? String.valueOf(year) : location + " · " + year);

        if (eventKey.equals(lastLoadedEventKey) && year == lastLoadedYear) {
            return;
        }
        lastLoadedEventKey = eventKey;
        lastLoadedYear = year;

        loadEventData(eventKey, year);
    }

    private void loadEventData(String eventKey, int year) {
        tvResultsCount.setText("Loading from The Blue Alliance...");
        TbaApiAccessService api = TbaApiAccessService.getInstance();

        api.fetchEventTeams(eventKey, teams -> {
            if (!isAdded()) return;
            teams.sort(Comparator.comparingInt(TbaTeam::getTeamNumber));
            cachedTeams = teams;
            requireActivity().runOnUiThread(() -> {
                if (currentTab == TAB_TEAMS) renderList();
            });
        });

        api.fetchEventMatches(eventKey, matches -> {
            if (!isAdded()) return;
            matches.sort(Comparator.comparingInt(TbaMatch::getMatchNumber));
            cachedMatches = matches;
            requireActivity().runOnUiThread(() -> {
                if (currentTab == TAB_MATCHES) renderList();
            });
        });

        api.fetchEventsSimple(year, events -> {
            if (!isAdded()) return;
            events.sort(Comparator.comparing(e -> e.getName() != null ? e.getName() : ""));
            cachedEvents = events;
            requireActivity().runOnUiThread(() -> {
                if (currentTab == TAB_EVENTS) renderList();
            });
        });
    }

    private void updateSearchHint() {
        if (currentTab == TAB_EVENTS) {
            etSearch.setHint("Search event name or city");
        } else if (currentTab == TAB_MATCHES) {
            etSearch.setHint("Search match number or team");
        } else {
            etSearch.setHint("Search team number or name");
        }
    }

    private void renderList() {
        String query = etSearch.getText() != null
                ? etSearch.getText().toString().trim().toLowerCase()
                : "";
        llTbaList.removeAllViews();

        if (currentTab == TAB_EVENTS) {
            int count = 0;
            for (TbaEvent event : cachedEvents) {
                String title = event.getName() != null ? event.getName() : event.getKey();
                String subtitle = (event.getCity() != null ? event.getCity() : "")
                        + (event.getStateProv() != null ? ", " + event.getStateProv() : "");
                if (!query.isEmpty()
                        && !title.toLowerCase().contains(query)
                        && !subtitle.toLowerCase().contains(query)) {
                    continue;
                }
                count++;
                addRow(title, subtitle.trim());
            }
            tvResultsCount.setText("Events · " + count);
        } else if (currentTab == TAB_MATCHES) {
            int count = 0;
            for (TbaMatch match : cachedMatches) {
                String level = match.getCompLevel() != null ? match.getCompLevel().toUpperCase() : "M";
                String title = level + " " + match.getMatchNumber();
                String subtitle = formatMatchSummary(match);
                if (!query.isEmpty()
                        && !title.toLowerCase().contains(query)
                        && !subtitle.toLowerCase().contains(query)) {
                    continue;
                }
                count++;
                addRow(title, subtitle);
            }
            tvResultsCount.setText("Matches · " + count);
        } else {
            int count = 0;
            for (TbaTeam team : cachedTeams) {
                String nickname = team.getNickname() != null ? team.getNickname() : "";
                String title = team.getTeamNumber() + " · " + nickname;
                String subtitle = (team.getCity() != null ? team.getCity() : "")
                        + (team.getStateProv() != null ? ", " + team.getStateProv() : "");
                if (!query.isEmpty()
                        && !title.toLowerCase().contains(query)
                        && !subtitle.toLowerCase().contains(query)) {
                    continue;
                }
                count++;
                addRow(title, subtitle.trim());
            }
            tvResultsCount.setText("Teams · " + count);
        }
    }

    private String formatMatchSummary(TbaMatch match) {
        if (match.getAlliances() == null) return "";
        int red = match.getAlliances().getRed() != null ? match.getAlliances().getRed().getScore() : -1;
        int blue = match.getAlliances().getBlue() != null ? match.getAlliances().getBlue().getScore() : -1;
        if (red < 0 || blue < 0) return "Upcoming";
        return "Red " + red + " · Blue " + blue;
    }

    private void addRow(String title, String subtitle) {
        LinearLayout row = new LinearLayout(requireContext());
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int padV = dpToPx(14);
        row.setPadding(0, padV, 0, padV);

        LinearLayout textCol = new LinearLayout(requireContext());
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText(title);
        tvTitle.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_primary));
        tvTitle.setTextSize(16f);

        TextView tvSub = new TextView(requireContext());
        tvSub.setText(subtitle);
        tvSub.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        tvSub.setTextSize(13f);

        textCol.addView(tvTitle);
        if (!subtitle.isEmpty()) {
            textCol.addView(tvSub);
        }

        ImageView chevron = new ImageView(requireContext());
        chevron.setImageResource(R.drawable.ic_chevron_right);
        chevron.setColorFilter(ContextCompat.getColor(requireContext(), R.color.text_secondary));
        chevron.setLayoutParams(new LinearLayout.LayoutParams(dpToPx(20), dpToPx(20)));

        row.addView(textCol);
        row.addView(chevron);
        llTbaList.addView(row);

        View divider = new View(requireContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1)));
        divider.setBackgroundColor(ContextCompat.getColor(requireContext(), R.color.divider_subtle));
        llTbaList.addView(divider);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}
