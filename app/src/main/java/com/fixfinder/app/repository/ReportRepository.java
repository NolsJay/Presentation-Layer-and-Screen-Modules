package com.fixfinder.app.repository;

import com.fixfinder.app.models.Report;
import com.fixfinder.app.utils.Constants;
import com.fixfinder.app.utils.ErrorMessages;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;

public class ReportRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private final CollectionReference col = db.collection(Constants.COL_REPORTS);

    public void submitReport(Report report, Callback<Void> callback) {
        DocumentReference docRef = col.document();
        report.setReportId(docRef.getId());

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
}
