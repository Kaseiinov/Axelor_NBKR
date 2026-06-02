package com.axelor.gts.web;

import com.axelor.gts.service.TirMessageProcessor;
import com.axelor.gts.service.TirMessageService;
import com.google.inject.Inject;
import com.google.inject.servlet.RequestScoped;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Path("/tir")
@RequestScoped
@RequiredArgsConstructor(onConstructor_ = @Inject)
public class TirRestController {

    private final TirMessageService service;

    @POST
    @Path("/exchange")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_XML)
    public Response exchange(String xmlPayload) {
        log.info("Incoming XML: {}", xmlPayload);
        String result = service.process(xmlPayload);
        return Response.ok(result).build();
    }

    @GET
    @Path("/messages")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getMessages() {
        return Response.ok(service.getTirMessages()).build();
    }
}
