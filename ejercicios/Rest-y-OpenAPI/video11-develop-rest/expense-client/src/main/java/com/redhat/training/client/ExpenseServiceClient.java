package com.redhat.training.client;

import com.redhat.training.model.Expense;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.GET;
import java.util.Set;

// TODO 10: Map this client interface to the "/expenses" path
// TODO 11: Register this interface as a REST Client with configKey = "expense-service"
public interface ExpenseServiceClient {

    // TODO 12: Annotate this method to send an HTTP GET request
    Set<Expense> getAll();

    // TODO 13: Annotate this method to send an HTTP POST request
    Expense create(Expense expense);
}
