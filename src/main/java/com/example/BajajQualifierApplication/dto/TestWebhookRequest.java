package com.example.BajajQualifierApplication.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public class TestWebhookRequest {
    @JsonProperty("finalQuery")
    private String finalQuery;

    public TestWebhookRequest() {
    }

    public TestWebhookRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }

    public String getFinalQuery() {
        return finalQuery;
    }

    public void setFinalQuery(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}

