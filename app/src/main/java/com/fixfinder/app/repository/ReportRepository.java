package com.fixfinder.app.repository;
import com.fixfinder.app.models.Report;
import java.util.ArrayList;
public class ReportRepository {
    public void submitReport(Report report, Callback<Void> callback) { callback.onError("Report API is not implemented yet."); }
    public void getAllReports(Callback<ArrayList<Report>> callback) { callback.onSuccess(new ArrayList<>()); }
    public void getReportsByStatus(String status, Callback<ArrayList<Report>> callback) { callback.onSuccess(new ArrayList<>()); }
    public void updateStatus(String reportId, String status, String adminUserId, Callback<Void> callback) { updateStatus(reportId,status,adminUserId,null,callback); }
    public void updateStatus(String reportId, String status, String adminUserId, String adminNotes, Callback<Void> callback) { callback.onError("Report API is not implemented yet."); }
}
