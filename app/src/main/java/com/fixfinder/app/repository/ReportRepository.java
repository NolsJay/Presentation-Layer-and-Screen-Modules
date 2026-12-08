package com.fixfinder.app.repository;

import com.fixfinder.app.models.Report;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class ReportRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_REPORTS);

    public void submitReport(Report report, Callback<Void> callback) {
        DocumentReference docRef = col.document();
        report.setReportId(docRef.getId());
        if (report.getStatus() == null) report.setStatus(Constants.REPORT_PENDING);

        docRef.set(report)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getAllReports(Callback<ArrayList<Report>> callback) {
        col.orderBy("createdAt", Query.Direction.DESCENDING).get()
                .addOnSuccessListener(snap -> {
                    ArrayList<Report> list = new ArrayList<>(snap.toObjects(Report.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void getReportsByStatus(String status, Callback<ArrayList<Report>> callback) {
        col.whereEqualTo("status", status)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(snap -> {
                    ArrayList<Report> list = new ArrayList<>(snap.toObjects(Report.class));
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }

    public void updateStatus(String reportId, String status, String adminUserId, Callback<Void> callback) {
        updateStatus(reportId, status, adminUserId, null, callback);
    }

    public void updateStatus(String reportId, String status, String adminUserId, String adminNotes, Callback<Void> callback) {
        Map<String, Object> updates = new HashMap<>();
        updates.put("status", status);
        updates.put("resolvedBy", adminUserId);
        updates.put("resolvedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        updates.put("updatedAt", com.google.firebase.firestore.FieldValue.serverTimestamp());
        if (adminNotes != null) updates.put("adminNotes", adminNotes);
        col.document(reportId).update(updates)
                .addOnSuccessListener(v -> callback.onSuccess(null))
                .addOnFailureListener(e -> callback.onError(ErrorMessages.firestore(e)));
    }
}
