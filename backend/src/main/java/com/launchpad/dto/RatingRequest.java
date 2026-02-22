package com.launchpad.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public class RatingRequest {

    @Min(1)
    @Max(5)
    private int score;

    private String notes;

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
