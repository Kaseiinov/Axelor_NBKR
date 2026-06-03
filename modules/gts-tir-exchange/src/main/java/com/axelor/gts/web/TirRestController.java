package com.axelor.gts.web;

import com.axelor.gts.service.TirMessageService;
import com.google.inject.Inject;
import com.google.inject.servlet.RequestScoped;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Path("/tir")
@RequestScoped
@RequiredArgsConstructor(onConstructor_ = @Inject)
@Tag(name = "TIR Exchange", description = "Service to exchange МДП (TIR-EPD)")
public class TirRestController {

    private final TirMessageService service;

    @POST
    @Path("/exchange")
    @Consumes(MediaType.APPLICATION_XML)
    @Produces(MediaType.APPLICATION_XML)
    @Operation(summary = "Send EPD message")
    public Response exchange(String xmlPayload) {
        log.info("Incoming request: {}", xmlPayload);
        String result = service.process(xmlPayload);
        log.info("Outgoing response: {}", result);
        return Response.ok(result).build();
    }

    @GET
    @Path("/messages")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get all saved TIR messages")
    public Response getMessages() {
        return Response.ok(service.getTirMessages()).build();
    }


}
