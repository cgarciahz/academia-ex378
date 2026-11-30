# 💡 Solución de Referencia — `lab-panache-guided`

## 1. `Article.java`
```java
package com.redhat.training.editorial;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;

@Entity
public class Article extends PanacheEntity {
    public String title;
    public int readingTimeMinutes;
}
```

## 2. `Author.java`
```java
package com.redhat.training.editorial;

import java.util.List;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;

@Entity
public class Author extends PanacheEntity {
    public String name;
    public String department;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    public List<Article> articles;
}
```

## 3. `AuthorResource.java`
```java
package com.redhat.training.editorial;

import java.net.URI;
import java.util.List;
import io.quarkus.panache.common.Sort;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;

@Path("/authors")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class AuthorResource {

    @GET
    public List<Author> listAuthors(
            @DefaultValue("id") @QueryParam("sortBy") String sortBy,
            @DefaultValue("0") @QueryParam("pageIndex") int pageIndex,
            @DefaultValue("25") @QueryParam("pageSize") int pageSize
    ) {
        return Author.findAll(Sort.by(filterSortBy(sortBy)))
                .page(pageIndex, pageSize)
                .list();
    }

    @GET
    @Path("/{id}")
    public Author getAuthor(@PathParam("id") Long id) {
        return Author.<Author>findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
    }

    @POST
    @Transactional
    public Response createAuthor(Author newAuthor, @Context UriInfo uriInfo) {
        newAuthor.persist();
        return Response.created(generateUri(newAuthor, uriInfo))
                .header("id", newAuthor.id)
                .entity(newAuthor)
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public Author updateAuthor(@PathParam("id") Long id, Author updated) {
        Author entity = Author.<Author>findByIdOptional(id)
                .orElseThrow(NotFoundException::new);
        entity.name = updated.name;
        entity.department = updated.department;
        return entity;
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public void deleteAuthor(@PathParam("id") Long id) {
        if (!Author.deleteById(id)) {
            throw new NotFoundException();
        }
    }

    private URI generateUri(Author author, UriInfo uriInfo) {
        return uriInfo.getAbsolutePathBuilder().path("/{id}").build(author.id);
    }

    private String filterSortBy(String sortBy) {
        if (!"id".equals(sortBy) && !"name".equals(sortBy)) {
            return "id";
        }
        return sortBy;
    }
}
```
