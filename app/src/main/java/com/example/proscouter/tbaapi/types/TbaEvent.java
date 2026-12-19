package com.example.proscouter.tbaapi.types;

public class TbaEvent {
    private String key;
    private String name;
    private String short_name;
    private String event_code;
    private int event_type;
    private String city;
    private String state_prov;
    private String country;
    private String start_date;
    private String end_date;
    private int year;

    public String getKey() { return key; }
    public String getName() { return name; }
    public String getShortName() { return short_name; }
    public String getEventCode() { return event_code; }
    public int getEventType() { return event_type; }
    public String getCity() { return city; }
    public String getStateProv() { return state_prov; }
    public String getCountry() { return country; }
    public String getStartDate() { return start_date; }
    public String getEndDate() { return end_date; }
    public int getYear() { return year; }
}
