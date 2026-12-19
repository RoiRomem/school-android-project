package com.example.proscouter.repositories;

import com.example.proscouter.models.CustomForm;
import com.example.proscouter.models.ScoutingEntry;
import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;

public class ScoutingRepository {
    private final FirebaseFirestore db;

    public ScoutingRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    private CollectionReference entriesRef(int teamNumber) {
        return db.collection("teams")
                .document(String.valueOf(teamNumber))
                .collection("scoutingEntries");
    }

    private CollectionReference formsRef(int teamNumber) {
        return db.collection("teams")
                .document(String.valueOf(teamNumber))
                .collection("customForms");
    }

    public Task<Void> saveEntry(int teamNumber, ScoutingEntry entry) {
        DocumentReference doc = (entry.getEntryId() == null || entry.getEntryId().isEmpty())
                ? entriesRef(teamNumber).document()
                : entriesRef(teamNumber).document(entry.getEntryId());
        entry.setEntryId(doc.getId());
        entry.setTeamNumber(teamNumber);
        return doc.set(entry);
    }

    public Task<QuerySnapshot> getEntriesForTeam(int teamNumber) {
        return entriesRef(teamNumber)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get();
    }

    public Task<QuerySnapshot> getEntriesForRobot(int teamNumber, int robotTeamNumber) {
        return entriesRef(teamNumber)
                .whereEqualTo("robotTeamNumber", robotTeamNumber)
                .get();
    }

    public Task<Void> deleteEntry(int teamNumber, String entryId) {
        return entriesRef(teamNumber).document(entryId).delete();
    }

    public Task<Void> saveCustomForm(int teamNumber, CustomForm form) {
        DocumentReference doc = (form.getFormId() == null || form.getFormId().isEmpty())
                ? formsRef(teamNumber).document()
                : formsRef(teamNumber).document(form.getFormId());
        form.setFormId(doc.getId());
        return doc.set(form);
    }

    public Task<QuerySnapshot> getCustomForms(int teamNumber) {
        return formsRef(teamNumber).get();
    }
}
