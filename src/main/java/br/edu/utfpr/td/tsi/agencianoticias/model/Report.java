package br.edu.utfpr.td.tsi.agencianoticias.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.DBRef;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Document(collection = "reports")
public class Report {
    @Id
    private String id;
 
    private String title;
  
    private String content;
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate creationDate;
   
    private Status status;

    @DBRef
    private Journalist journalist;
    @DBRef
    private List<Subject> subjects;

    public enum Status {
        IN_PRODUCTION, PUBLISHED, CANCELLED
    }

    public Report() {
        this.id = null;
        this.subjects = new ArrayList<>();
    }

    // Getters
    public String getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getContent() {
        return content;
    }

    public LocalDate getCreationDate() {
        return creationDate;
    }

    public Status getStatus() {
        return status;
    }

    public Journalist getJournalist() {
        return journalist;
    }

    public List<Subject> getSubjects() {
        return subjects;
    }

    // Setters
    public void setId(String id) {
        this.id = id;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setCreationDate(LocalDate creationDate) {
        this.creationDate = creationDate;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public void setJournalist(Journalist journalist) {
        this.journalist = journalist;
    }

    public void setSubjects(List<Subject> subjects) {
        this.subjects = subjects != null ? subjects : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "Report{id='" + id + "', title='" + title + "', creationDate=" + creationDate + ", status=" + status + "}";
    }
}