package com.example.bajaj_finserv_health.dto;

public class SubmissionRequest {
    private String finalQuery;

    public SubmissionRequest() {}

    public SubmissionRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }

    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}
