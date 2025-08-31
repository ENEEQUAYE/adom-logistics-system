package com.adomlogistics.model;

public class Driver {
    public String id;
    public String name;
    public int experienceYears;
    public boolean available;
    public String homeBase;
    public int recentDelays;
    public int infractions;

    public Driver() {}

    public Driver(String id, String name, int experienceYears, boolean available,
                  String homeBase, int recentDelays, int infractions) {
        this.id = id; this.name = name; this.experienceYears = experienceYears; this.available = available;
        this.homeBase = homeBase; this.recentDelays = recentDelays; this.infractions = infractions;
    }

    @Override
    public String toString() {
        return id + " " + name + " exp=" + experienceYears + " avail=" + available + " base=" + homeBase
                + " delays=" + recentDelays + " infractions=" + infractions;
    }
}
