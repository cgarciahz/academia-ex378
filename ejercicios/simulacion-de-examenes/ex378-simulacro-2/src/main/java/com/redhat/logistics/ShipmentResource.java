package com.redhat.logistics;

import java.util.List;
import java.util.Map;

import io.smallrye.mutiny.Uni;
import jakarta.annotation.PostConstruct;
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

// TODO 7.1: Protect this resource with @DenyAll at class level (then override per method!)
// MIRA: Acá se usa @RequestScoped porque esta clase maneja contexto/identidad por petición HTTP
// (por ejemplo JsonWebToken, @Claim o SecurityContext); cada request recibe su propia instancia.
@Path("/shipments")
@RequestScoped
@Produces(MediaType.APPLICATION_JSON)
@DenyAll 
public class ShipmentResource {

    // TODO 7.2: Inject @ConfigProperty for "logistics.region" (default "UNKNOWN")
    // and "logistics.max-weight" (default "500.0")
    @ConfigProperty(name = "logistics.region", defaultValue ="UNKNOWN")    
    String region = "UNKNOWN";

    @ConfigProperty(name = "logistics.max-weight", defaultValue ="500.0")  
    double maxWeight = 500.0;

    @Inject
    CustomsService customsService;

    @Inject
    JsonWebToken jwt;

    // TODO 7.3: Allow public access with @PermitAll, add @GET and @Operation(summary = "List all shipments")
    // Return Shipment.listAll()
    @PermitAll
    @GET 
    @Operation(summary = "List all shipments")
    public List<Shipment> listAll() {
        return Shipment.listAll();
    }

    // TODO 7.4: Expose GET /shipments/filter?country=...&minWeight=... with @PermitAll
    // Call Shipment.findByWarehouseCountryAndMinWeight(country, minWeight)
    @GET 
    @Path("filter")
    @PermitAll 
    public List<Shipment> filter(
            @QueryParam("country") String country,
            @QueryParam("minWeight") @DefaultValue("0.0") double minWeight) {
        return Shipment.findByWarehouseCountryAndMinWeight(country, minWeight);
    }

    // TODO 7.5: Expose GET /shipments/paged?status=...&page=...&size=... with @PermitAll
    // Call Shipment.findPagedByStatus(status, page, size)
    @GET 
    @Path("/paged")
    @PermitAll 
    public List<Shipment> paged(
            @QueryParam("status") @DefaultValue("PENDING") String status,
            @QueryParam("page") @DefaultValue("0") int page,
            @QueryParam("size") @DefaultValue("2") int size) {
        return Shipment.findPagedByStatus(status, page, size);
    }

    // TODO 7.6: Expose GET /shipments/me with @RolesAllowed({"Dispatcher", "Supervisor"})
    // Return a Map with:
    // - "user": ctx.getUserPrincipal().getName()
    // - "isSupervisor": ctx.isUserInRole("Supervisor")
    // - "hub": jwt.getClaim("hub")
    // - "canApprove": permissions.getBoolean("canApprove") (from JsonObject permissions = jwt.getClaim("permissions"))
    // - "maxLimit": permissions.getInt("maxLimit")
    // - "region": region (from @ConfigProperty)
    @GET
    @Path("/me")
    @RolesAllowed({"Dispatcher", "Supervisor"})
    public Map<String, Object> me(@Context SecurityContext ctx) {

        String user = ctx.getUserPrincipal().getName();
        boolean isSupervisor = ctx.isUserInRole("Supervisor");
        String hub = jwt.getClaim("hub");
        JsonObject permisos = jwt.getClaim("permissions");
        boolean canApprove = permisos.getBoolean("canApprove");
        int maxLimit = permisos.getInt("maxLimit");



        return Map.of(
        "user", user,
        "isSupervisor", isSupervisor,
        "hub", hub,
        "canApprove", canApprove,
        "maxLimit", maxLimit,
        "region", region
    );
    }

    // TODO 7.7: Expose POST /shipments with:
    // - @POST, @Consumes(MediaType.APPLICATION_JSON), @RolesAllowed("Supervisor"), @Transactional
    // - OpenAPI @Operation(summary = "Create shipment")
    // - OpenAPI @APIResponse(responseCode = "201", description = "Shipment created")
    // - OpenAPI @APIResponse(responseCode = "400", description = "Weight exceeds max allowed")
    // Logic:
    // - If shipment.weight != null && shipment.weight > maxWeight, return Response.status(400).build()
    // - Otherwise shipment.persist() and return Response.status(201).entity(shipment).build()

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @RolesAllowed({"Supervisor"})
    @Transactional
    @Operation(summary = "Create shipment")
    @APIResponse(responseCode = "201", description = "Shipment created")
    @APIResponse(responseCode =  "400", description = "Weight exceeds max allowed")
    public Response create(Shipment shipment) {

        if(shipment.weight != null && shipment.weight > maxWeight){
            return Response.status(400).build();        
        }
        
        shipment.persist();

        return Response.status(201).entity(shipment).build();
    }

    // TODO 7.8: Expose POST /shipments/{trackingCode}/clear with @PermitAll, @Produces(MediaType.TEXT_PLAIN)
    // Delegate to customsService.clearShipment(trackingCode)
    @POST    
    @Path("/{trackingCode}/clear")
    @PermitAll 
    @Produces(MediaType.TEXT_PLAIN)
    public Uni<String> clear(@PathParam("trackingCode") String trackingCode) {
        return customsService.clearShipment(trackingCode);
    }
}
