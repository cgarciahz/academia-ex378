package com.redhat.clinic;

import java.util.List;
import java.util.Map;

import io.smallrye.mutiny.Uni;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.JsonObject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DefaultValue;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.SecurityContext;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.jwt.JsonWebToken;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

// TODO 6.1: Protect this resource with @DenyAll at class level (override per method!)
// MIRA: Acá se usa @RequestScoped porque esta clase maneja contexto/identidad por petición HTTP
// (por ejemplo JsonWebToken, @Claim o SecurityContext); cada request recibe su propia instancia.
@Path("/patients")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class PatientResource {

    // TODO 6.2: Inject @ConfigProperty for "clinic.hospital-name" (default "UNKNOWN")
    // and "clinic.max-severity" (default "5")
    String hospitalName = "UNKNOWN";
    int maxSeverity = 5;

    @Inject
    LabService labService;

    @Inject
    JsonWebToken jwt;

    // TODO 6.3: Allow public access with @PermitAll, add @GET and @Operation(summary = "List all patients")
    // Return Patient.listAll()
    public List<Patient> listAll() {
        return List.of();
    }

    // TODO 6.4: Expose GET /patients/filter?wing=...&minSeverity=... with @PermitAll
    // Call Patient.findByDepartmentWingAndMinSeverity(wing, minSeverity)
    public List<Patient> filter(
            @QueryParam("wing") String wing,
            @QueryParam("minSeverity") @DefaultValue("1") int minSeverity) {
        return List.of();
    }

    // TODO 6.5: Expose GET /patients/paged?status=...&page=...&size=... with @PermitAll
    // Call Patient.findPagedByStatus(status, page, size)
    public List<Patient> paged(
            @QueryParam("status") @DefaultValue("ADMITTED") String status,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("2") int size) {
        return List.of();
    }

    // TODO 6.6: Expose GET /patients/staff-profile with @RolesAllowed({"Nurse", "Doctor"})
    // Return a Map with:
    // - "staff": ctx.getUserPrincipal().getName()
    // - "isDoctor": ctx.isUserInRole("Doctor")
    // - "shift": jwt.getClaim("shift")
    // - "badgeLevel": badge.getInt("level") (from JsonObject badge = jwt.getClaim("badge"))
    // - "wing": badge.getString("wing")
    // - "hospital": hospitalName (from @ConfigProperty)
    @GET
    @Path("/staff-profile")
    public Map<String, Object> staffProfile(@Context SecurityContext ctx) {
        return Map.of();
    }

    // TODO 6.7: Expose POST /patients with:
    // - @POST, @Consumes(MediaType.APPLICATION_JSON), @RolesAllowed("Doctor"), @Transactional
    // - OpenAPI @Operation(summary = "Admit patient")
    // - OpenAPI @APIResponse(responseCode = "201", description = "Patient admitted")
    // - OpenAPI @APIResponse(responseCode = "400", description = "Invalid severity level")
    // Logic:
    // - If patient.severity == null || patient.severity < 1 || patient.severity > maxSeverity, return Response.status(400).build()
    // - Otherwise patient.persist() and return Response.status(201).entity(patient).build()
    public Response admit(Patient patient) {
        return Response.status(501).build();
    }

    // TODO 6.8: Expose POST /patients/{recordCode}/lab with @PermitAll, @Produces(MediaType.TEXT_PLAIN)
    // Delegate to labService.runAnalysis(recordCode)
    public Uni<String> requestLab(@PathParam("recordCode") String recordCode) {
        return labService.runAnalysis(recordCode);
    }
}
