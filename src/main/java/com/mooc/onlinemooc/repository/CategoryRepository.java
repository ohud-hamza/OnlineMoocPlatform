
package com.mooc.onlinemooc.repository;

import com.mooc.onlinemooc.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryRepository extends JpaRepository<Category, Long> {
}
