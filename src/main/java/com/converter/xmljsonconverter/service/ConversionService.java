package com.converter.xmljsonconverter.service;

import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;
public class ConversionService {

    private final XmlMapper xmlMapper = new XmlMapper();

    private final ObjectMapper jsonMapper = new ObjectMapper();

    // XML vers JSON
    public String xmlToJson(String xml) throws Exception {

        JsonNode node = xmlMapper.readTree(xml);

        ObjectNode result = jsonMapper.createObjectNode();

        result.set("etudiants", node.get("etudiant"));

        return jsonMapper.writerWithDefaultPrettyPrinter()
                .writeValueAsString(result);
    }

    public String jsonToXml(String json) throws Exception {

        JsonNode root = jsonMapper.readTree(json);

        JsonNode students = root.get("etudiants");

        if (students == null || !students.isArray()) {
            throw new IllegalArgumentException(
                    "The JSON must contain an etudiants array"
            );
        }

        StringBuilder xml = new StringBuilder();

        xml.append("<etudiants>\n");

        for (JsonNode student : students) {

            xml.append("    <etudiant>\n");

            xml.append("        <id>")
                    .append(student.path("id").asText())
                    .append("</id>\n");

            xml.append("        <nom>")
                    .append(escapeXml(student.path("nom").asText()))
                    .append("</nom>\n");

            xml.append("        <age>")
                    .append(student.path("age").asText())
                    .append("</age>\n");

            xml.append("        <filiere>")
                    .append(escapeXml(student.path("filiere").asText()))
                    .append("</filiere>\n");

            xml.append("    </etudiant>\n");
        }

        xml.append("</etudiants>");

        return xml.toString();
    }

    private String escapeXml(String value) {

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&apos;");
    }
}
