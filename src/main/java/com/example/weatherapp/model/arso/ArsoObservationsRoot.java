package com.example.weatherapp.model.arso;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;

import java.util.ArrayList;
import java.util.List;

@XmlRootElement(name = "data")
@XmlAccessorType(XmlAccessType.FIELD)
public class ArsoObservationsRoot {

    @XmlElement(name = "metData")
    private List<ArsoMetData> metDataList = new ArrayList<>();

    public List<ArsoMetData> getMetDataList() {
        return metDataList;
    }

    public void setMetDataList(List<ArsoMetData> metDataList) {
        this.metDataList = metDataList;
    }
}

