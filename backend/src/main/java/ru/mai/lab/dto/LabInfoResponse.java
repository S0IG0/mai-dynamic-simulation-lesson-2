package ru.mai.lab.dto;

import java.util.List;

public class LabInfoResponse {

    private String title;
    private String authors;
    private List<String> tasks;

    public LabInfoResponse(String title, String authors, List<String> tasks) {
        this.title = title;
        this.authors = authors;
        this.tasks = tasks;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public List<String> getTasks() {
        return tasks;
    }

    public void setTasks(List<String> tasks) {
        this.tasks = tasks;
    }
}
