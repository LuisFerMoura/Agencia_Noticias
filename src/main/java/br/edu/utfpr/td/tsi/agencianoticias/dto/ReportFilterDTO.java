package br.edu.utfpr.td.tsi.agencianoticias.dto;

import br.edu.utfpr.td.tsi.agencianoticias.model.Report;

public class ReportFilterDTO {
    private String journalistId;
    private String subjectId;
    private Report.Status status;

    // Getters
    public String getJournalistId() {
        return journalistId;
    }

    public String getSubjectId() {
        return subjectId;
    }

    public Report.Status getStatus() {
        return status;
    }

    // Setters
    public void setJournalistId(String journalistId) {
        this.journalistId = journalistId;
    }

    public void setSubjectId(String subjectId) {
        this.subjectId = subjectId;
    }

    public void setStatus(Report.Status status) {
        this.status = status;
    }
}