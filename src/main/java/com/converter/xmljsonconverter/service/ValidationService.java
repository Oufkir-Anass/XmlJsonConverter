
package com.converter.xmljsonconverter.service;

import java.io.StringReader;
import java.io.InputStream;

import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

public class ValidationService {
    public boolean validateXML(String xml) throws Exception {

        InputStream xsdFile = getClass()
                .getClassLoader()
                .getResourceAsStream("xsd/etudiant.xsd");

        if (xsdFile == null) {
            throw new Exception("XSD file not found in resources!");
        }

        try {
            SchemaFactory factory = SchemaFactory.newInstance(
                    XMLConstants.W3C_XML_SCHEMA_NS_URI
            );

            Schema schema = factory.newSchema(
                    new StreamSource(xsdFile)
            );

            Validator validator = schema.newValidator();

            validator.validate(
                    new StreamSource(new StringReader(xml))
            );

            return true;

        } catch (Exception e) {

            System.out.println("VALIDATION ERROR:");
            e.printStackTrace();

            throw e;

        } finally {
            xsdFile.close();
        }
    }

}
