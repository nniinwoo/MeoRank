package com.meorang.api.style.repository;

import com.meorang.api.style.domain.HairStyle;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HairStyleRepository extends JpaRepository<HairStyle, Long> {

    Optional<HairStyle> findBySlug(String slug);

    List<HairStyle> findAllByOrderByNameAsc();
}

