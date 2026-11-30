package com.redhat.clinic;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

// MIRA: Acá se usa @ApplicationScoped porque ClientHeadersFactory no guarda estado por petición;
// recibe incomingHeaders y clientOutgoingHeaders como parámetros en cada invocación del REST Client.
@ApplicationScoped
public class CustomHeadersFactory implements ClientHeadersFactory {

    @Override
    public MultivaluedMap<String, String> update(
            MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        MultivaluedMap<String, String> result = new MultivaluedHashMap<>();
        String auth = incomingHeaders.getFirst("Authorization");
        if (auth != null) {
            result.add("Authorization", auth);
        }
        result.add("X-Clinic-Source", "triage-service");
        return result;
    }
}
