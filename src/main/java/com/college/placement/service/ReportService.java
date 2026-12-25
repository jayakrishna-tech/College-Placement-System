package com.college.placement.service;

import com.college.placement.entity.EligibilityStatus;

public interface ReportService {

    byte[] exportResultsToExcel(String title, Integer companyId, Integer departmentId,
                                EligibilityStatus status, Short batchYear, String keyword);

    byte[] exportResultsToPdf(String title, Integer companyId, Integer departmentId,
                              EligibilityStatus status, Short batchYear, String keyword);

    byte[] exportCompanySummaryToExcel();

    byte[] exportDepartmentSummaryToExcel();
}
