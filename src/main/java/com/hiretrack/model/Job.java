package com.hiretrack.model;

public class Job extends BaseEntity {

    private String title;
    private String company;
    private String location;
    private String statusType;

    public Job() {
    }

    public Job(String title, String company, String location, String statusType) {
        this.title = title;
        this.company = company;
        this.location = location;
        this.statusType = statusType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCompany() {
        return company;
    }

    public void setCompany(String company) {
        this.company = company;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatusType() {
        return statusType;
    }

    public void setStatusType(String statusType) {
        this.statusType = statusType;
    }

    @Override
    public String toString() {
        return String.format("[%d] %s @ %s (%s) [%s]",
                getId(), title, company, location != null ? location : "—", statusType);
    }
}
