package com.redhat.clinic;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;
import org.eclipse.microprofile.rest.client.ext.ClientHeadersFactory;

// MIRA: Acá se usa @ApplicationScoped porque ClientHeadersFactory no guarda estado por petición.
// TODO (Headers): Implementa update(...) para propagar Authorization y agregar X-Clinic-Source = triage-service,
// y registra esta fábrica en LabClient con @RegisterClientHeaders(CustomHeadersFactory.class)
@ApplicationScoped
public class CustomHeadersFactory implements ClientHeadersFactory {

    @Override
    public MultivaluedMap<String, String> update(
            MultivaluedMap<String, String> incomingHeaders,
            MultivaluedMap<String, String> clientOutgoingHeaders) {
        return new MultivaluedHashMap<>();
    }
}
