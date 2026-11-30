package com.redhat.training;

import java.util.Set;
import java.util.UUID;

import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

// TODO 3: Expose this resource at "/expenses"
// TODO 4: Configure this resource to consume and produce MediaType.APPLICATION_JSON
public class ExpenseResource {

    // TODO 5: Inject the ExpenseService bean
    public ExpenseService expenseService;

    // TODO 6: Handle HTTP GET requests and return the set of expenses from expenseService.list()
    public Set<Expense> list() {
        return null;
    }

    // TODO 7: Handle HTTP POST requests and create the expense using expenseService.create(expense)
    public Expense create(Expense expense) {
        return null;
    }

    // TODO 8: Handle HTTP DELETE requests at sub-path "{uuid}"
    // Bind the "uuid" path parameter. If !expenseService.delete(uuid), throw a WebApplicationException
    // with Response.Status.NOT_FOUND (or NotFoundException). Otherwise, return expenseService.list()
    public Set<Expense> delete(UUID uuid) {
        return null;
    }

    // TODO 9: Handle HTTP PUT requests and update the expense using expenseService.update(expense)
    public void update(Expense expense) {

    }
}
