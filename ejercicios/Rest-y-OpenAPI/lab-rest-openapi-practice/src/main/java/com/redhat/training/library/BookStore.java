package com.redhat.training.library;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;
import jakarta.enterprise.context.ApplicationScoped;

// MIRA: Acá se usa @ApplicationScoped porque este bean/servicio no guarda estado por petición HTTP;
// una única instancia compartida atiende a todas las solicitudes.
@ApplicationScoped
public class BookStore {

    private final Map<Long, Book> store = new ConcurrentHashMap<>();
    private final AtomicLong seq = new AtomicLong(0);

    public List<Book> findAll(String sortBy, int pageIndex, int pageSize) {
        Comparator<Book> comparator = "title".equalsIgnoreCase(sortBy)
                ? Comparator.comparing(b -> b.title, String.CASE_INSENSITIVE_ORDER)
                : Comparator.comparing(b -> b.id);

        return store.values().stream()
                .sorted(comparator)
                .skip((long) Math.max(0, pageIndex) * Math.max(1, pageSize))
                .limit(Math.max(1, pageSize))
                .collect(Collectors.toList());
    }

    public Optional<Book> findById(Long id) {
        return Optional.ofNullable(store.get(id));
    }

    public Book create(Book book) {
        long id = seq.incrementAndGet();
        Book created = new Book(id, book.title, book.author, book.pages);
        store.put(id, created);
        return created;
    }

    public Optional<Book> update(Long id, Book updated) {
        if (!store.containsKey(id)) {
            return Optional.empty();
        }
        Book saved = new Book(id, updated.title, updated.author, updated.pages);
        store.put(id, saved);
        return Optional.of(saved);
    }

    public boolean delete(Long id) {
        return store.remove(id) != null;
    }

    public void clear() {
        store.clear();
        seq.set(0);
    }
}
