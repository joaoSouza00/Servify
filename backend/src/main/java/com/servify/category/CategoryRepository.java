package com.servify.category;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Short> {

    List<Category> findAllByOrderByNameAsc();

    Optional<Category> findBySlug(String slug);
}
