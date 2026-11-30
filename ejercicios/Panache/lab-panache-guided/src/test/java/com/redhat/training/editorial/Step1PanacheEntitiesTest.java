package com.redhat.training.editorial;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class Step1PanacheEntitiesTest {

    @BeforeEach
    @Transactional
    void cleanDb() {
        Author.<Author>listAll().forEach(a -> a.delete());
        Article.deleteAll();
    }

    @Test
    @Transactional
    @DisplayName("1. Author y Article extienden PanacheEntity y guardan en cascada con @OneToMany(cascade = CascadeType.ALL)")
    void testPersistAuthorWithArticlesInCascade() {
        Article a1 = new Article();
        a1.title = "Quarkus Panache Active Record";
        a1.readingTimeMinutes = 10;

        Article a2 = new Article();
        a2.title = "Mastering Transactions";
        a2.readingTimeMinutes = 15;

        Author author = new Author();
        author.name = "Carlos";
        author.department = "Cloud Architecture";
        author.articles = new java.util.ArrayList<>(List.of(a1, a2));

        author.persist();

        assertNotNull(author.id, "El ID numérico de Author debe autogenerarse por PanacheEntity");
        assertEquals(1, Author.count());
        assertEquals(2, Article.count(), "Los 2 artículos deben guardarse automáticamente gracias a CascadeType.ALL");
    }
}
