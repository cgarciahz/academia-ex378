package com.redhat.training.courses;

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
public class CourseStore {

    private final Map<Long, Course> courses = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    public List<Course> findAll(String sortBy, int pageIndex, int pageSize) {
        Comparator<Course> comparator = "name".equalsIgnoreCase(sortBy)
                ? Comparator.comparing(c -> c.name, String.CASE_INSENSITIVE_ORDER)
                : Comparator.comparing(c -> c.id);

        return courses.values().stream()
                .sorted(comparator)
                .skip((long) Math.max(0, pageIndex) * Math.max(1, pageSize))
                .limit(Math.max(1, pageSize))
                .collect(Collectors.toList());
    }

    public Optional<Course> findById(Long id) {
        return Optional.ofNullable(courses.get(id));
    }

    public Course create(Course course) {
        long id = sequence.incrementAndGet();
        Course created = new Course(id, course.code, course.name, course.durationHours);
        courses.put(id, created);
        return created;
    }

    public Optional<Course> update(Long id, Course updated) {
        if (!courses.containsKey(id)) {
            return Optional.empty();
        }
        Course saved = new Course(id, updated.code, updated.name, updated.durationHours);
        courses.put(id, saved);
        return Optional.of(saved);
    }

    public boolean delete(Long id) {
        return courses.remove(id) != null;
    }

    public void clear() {
        courses.clear();
        sequence.set(0);
    }
}
