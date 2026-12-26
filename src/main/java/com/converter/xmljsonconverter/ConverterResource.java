
package com.converter.xmljsonconverter;

import com.converter.xmljsonconverter.service.ValidationService;
import com.converter.xmljsonconverter.service.ConversionService;

import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/converter")
public class ConverterResource {

    private ValidationService validationService =
            new ValidationService();

    @GET
    @Path("/health")
    @Produces(MediaType.APPLICATION_JSON)
    public String healthCheck() {

        return "{\"status\":\"UP\","
                + "\"service\":\"XML-JSON Converter\"}";
    }

    @POST
    @Path("/validate")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_JSON)
    public Response validateXML(String xml) {

        try {
            validationService.validateXML(xml);

            return Response.ok(
                    "{\"valid\":true,\"message\":\"XML is valid\"}"
            ).build();

        } catch (Exception e) {

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("{\"valid\":false,"
                            + "\"message\":\"XML validation failed\"}")
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }

    @POST
    @Path("/json-to-xml")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_XML)
    public Response convertJsonToXml(String json) {

        try {
            ConversionService service = new ConversionService();

            String xml = service.jsonToXml(json);

            return Response.ok(xml)
                    .type(MediaType.APPLICATION_XML)
                    .build();

        } catch (Exception e) {

            e.printStackTrace();

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("<error>" + e.getMessage() + "</error>")
                    .type(MediaType.APPLICATION_XML)
                    .build();
        }
    }

    @POST
    @Path("/xml-to-json")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_JSON)
    public Response convertXmlToJson(String xml) {

        try {
            // Validation
            validationService.validateXML(xml);

            // Conversion
            ConversionService service = new ConversionService();

            String json = service.xmlToJson(xml);

            return Response.ok(json)
                    .type(MediaType.APPLICATION_JSON)
                    .build();

        } catch (Exception e) {

            e.printStackTrace();

            String error = "{\"valid\":false,"
                    + "\"message\":\"Invalid XML or conversion error\"}";

            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(error)
                    .type(MediaType.APPLICATION_JSON)
                    .build();
        }
    }
}
