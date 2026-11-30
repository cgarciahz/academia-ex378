package com.redhat.training.service;

import com.redhat.training.client.ExpenseServiceClient;
import io.quarkus.test.junit.QuarkusTest;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@QuarkusTest
public class ClientResourceTest {

    @Test
    @DisplayName("TODO 10, 11, 12 & 13: ExpenseServiceClient tiene @Path('/expenses'), @RegisterRestClient(configKey='expense-service'), @GET y @POST")
    void testExpenseServiceClientAnnotations() throws Exception {
        Path path = ExpenseServiceClient.class.getAnnotation(Path.class);
        assertNotNull(path, "ExpenseServiceClient debe tener @Path(\"/expenses\")");
        assertEquals("/expenses", path.value(), "El valor de @Path en ExpenseServiceClient debe ser '/expenses'");

        RegisterRestClient reg = ExpenseServiceClient.class.getAnnotation(RegisterRestClient.class);
        assertNotNull(reg, "ExpenseServiceClient debe tener @RegisterRestClient(configKey = \"expense-service\")");
        assertEquals("expense-service", reg.configKey(), "El configKey de @RegisterRestClient debe ser 'expense-service'");

        Method getAll = ExpenseServiceClient.class.getMethod("getAll");
        assertNotNull(getAll.getAnnotation(GET.class), "El método getAll() debe tener @GET");

        Method create = ExpenseServiceClient.class.getMethods()[0].getName().equals("create")
                ? ExpenseServiceClient.class.getMethods()[0]
                : ExpenseServiceClient.class.getMethods()[1];
        assertNotNull(create.getAnnotation(POST.class), "El método create() debe tener @POST");
    }

    @Test
    @DisplayName("TODO 14 & 15: ClientResource inyecta @RestClient y application.properties define la URL http://localhost:8080")
    void testClientResourceAndConfig() throws Exception {
        Field serviceField = ClientResource.class.getDeclaredField("service");
        assertTrue(serviceField.isAnnotationPresent(RestClient.class),
                "El campo 'service' en ClientResource debe estar anotado con @RestClient");

        String url = ConfigProvider.getConfig().getValue("quarkus.rest-client.expense-service.url", String.class);
        assertEquals("http://localhost:8080", url,
                "quarkus.rest-client.expense-service.url debe ser 'http://localhost:8080'");
    }
}
