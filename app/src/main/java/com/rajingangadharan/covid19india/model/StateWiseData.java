package com.rajingangadharan.covid19india.model;

public class StateWiseData {
    private String stateName, stateCode, staConfirmed, staActive, staRecovered, staDeceased, staLastUpdate, staDelCon, staDelRec, staDelDeceased;

    public StateWiseData(String stateName, String stateCode, String staConfirmed, String staActive, String staRecovered, String staDeceased, String staLastUpdate, String staDelCon, String staDelRec, String staDelDeceased) {
        this.stateName = stateName;
        this.stateCode = stateCode;
        this.staConfirmed = staConfirmed;
        this.staActive = staActive;
        this.staRecovered = staRecovered;
        this.staDeceased = staDeceased;
        this.staLastUpdate = staLastUpdate;
        this.staDelCon = staDelCon;
        this.staDelRec = staDelRec;
        this.staDelDeceased = staDelDeceased;
    }

    public String getStateName() {
        return stateName;
    }

    public String getStateCode() {
        return stateCode;
    }

    public String getStaConfirmed() {
        return staConfirmed;
    }

    public String getStaActive() {
        return staActive;
    }

    public String getStaRecovered() {
        return staRecovered;
    }

    public String getStaDeceased() {
        return staDeceased;
    }

    public String getStaLastUpdate() {
        return staLastUpdate;
    }

    public String getStaDelCon() {
        return staDelCon;
    }

    public String getStaDelRec() {
        return staDelRec;
    }

    public String getStaDelDeceased() {
        return staDelDeceased;
    }
}
