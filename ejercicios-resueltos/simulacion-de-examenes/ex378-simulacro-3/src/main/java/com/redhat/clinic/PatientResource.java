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

// MIRA: Acá se usa @RequestScoped porque este recurso inyecta JsonWebToken (identidad del usuario por petición).
// Si fuera @ApplicationScoped, no sería seguro/válido al inyectar @Claim o estado por usuario HTTP.
@DenyAll
@Path("/patients")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
public class PatientResource {

    @ConfigProperty(name = "clinic.hospital-name", defaultValue = "UNKNOWN")
    String hospitalName;

    @ConfigProperty(name = "clinic.max-severity", defaultValue = "5")
    int maxSeverity;

    @Inject
    LabService labService;

    @Inject
    JsonWebToken jwt;

    @GET
    @PermitAll
    @Operation(summary = "List all patients")
    public List<Patient> listAll() {
        return Patient.listAll();
    }

    @GET
    @Path("/filter")
    @PermitAll
    public List<Patient> filter(
            @QueryParam("wing") String wing,
            @QueryParam("minSeverity") @DefaultValue("1") int minSeverity) {
        return Patient.findByDepartmentWingAndMinSeverity(wing, minSeverity);
    }

    @GET
    @Path("/paged")
    @PermitAll
    public List<Patient> paged(
            @QueryParam("status") @DefaultValue("ADMITTED") String status,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("2") int size) {
        return Patient.findPagedByStatus(status, page, size);
    }

    @GET
    @Path("/staff-profile")
    @RolesAllowed({"Nurse", "Doctor"})
    public Map<String, Object> staffProfile(@Context SecurityContext ctx) {
        JsonObject badge = jwt.getClaim("badge");
        return Map.of(
            "staff", ctx.getUserPrincipal().getName(),
            "isDoctor", ctx.isUserInRole("Doctor"),
            "shift", jwt.getClaim("shift"),
            "badgeLevel", badge.getInt("level"),
            "wing", badge.getString("wing"),
            "hospital", hospitalName
        );
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed("Doctor")
    @Transactional
    @Operation(summary = "Admit patient")
    @APIResponse(responseCode = "201", description = "Patient admitted")
    @APIResponse(responseCode = "400", description = "Invalid severity level")
    public Response admit(Patient patient) {
        if (patient.severity == null || patient.severity < 1 || patient.severity > maxSeverity) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        patient.persist();
        return Response.status(Response.Status.CREATED).entity(patient).build();
    }

    @POST
    @Path("/{recordCode}/lab")
    @PermitAll
    @Produces(MediaType.TEXT_PLAIN)
    public Uni<String> requestLab(@PathParam("recordCode") String recordCode) {
        return labService.runAnalysis(recordCode);
    }
}
