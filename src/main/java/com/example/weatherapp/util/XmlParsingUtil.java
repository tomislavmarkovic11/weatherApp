package com.example.weatherapp.util;

import com.example.weatherapp.exception.ArsoParsingException;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;

import java.io.StringReader;

public class XmlParsingUtil {

    private XmlParsingUtil() {
        // utility class
    }

    @SuppressWarnings("unchecked")
    public static <T> T unmarshal(String xml, Class<T> clazz) {
        try {
            JAXBContext context = JAXBContext.newInstance(clazz);
            Unmarshaller unmarshaller = context.createUnmarshaller();
            return (T) unmarshaller.unmarshal(new StringReader(xml));
        } catch (JAXBException e) {
            throw new ArsoParsingException("Failed to parse ARSO XML response", e);
        }
    }
}

