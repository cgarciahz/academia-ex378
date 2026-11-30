package com.redhat.exam;

import java.util.List;
import java.util.Optional;

/**
 * Temporary stub so the starter project compiles before you convert Park
 * into a real Panache Active Record Entity.
 * Do NOT extend this in your final solution!
 */
public class FakePanacheEntity {
    public Long id;

    public void persist() {
        throw new UnsupportedOperationException("Replace FakePanacheEntity with PanacheEntity");
    }

    public static <T> List<T> listAll() {
        return List.of();
    }

    public static <T> Optional<T> findByIdOptional(Object id) {
        return Optional.empty();
    }

    public static long count() {
        return 0;
    }
}
