package com.example.proscouter.tbaapi.types;

public class TbaTeam {
    private String key;
    private int team_number;
    private String nickname;
    private String name;
    private String city;
    private String state_prov;
    private String country;
    private String school_name;
    private int rookie_year;

    public String getKey() { return key; }
    public int getTeamNumber() { return team_number; }
    public String getNickname() { return nickname; }
    public String getName() { return name; }
    public String getCity() { return city; }
    public String getStateProv() { return state_prov; }
    public String getCountry() { return country; }
    public String getSchoolName() { return school_name; }
    public int getRookieYear() { return rookie_year; }
}
