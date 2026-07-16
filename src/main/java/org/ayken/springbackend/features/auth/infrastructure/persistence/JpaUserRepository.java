package org.ayken.springbackend.features.auth.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

interface JpaUserRepository extends JpaRepository<UserEntity, Long> {
    Optional<UserEntity> findByEmail(String email);
    boolean existsByEmail(String email);

    @Query("SELECT u FROM UserEntity u WHERE LOWER(u.name) LIKE %:query% OR LOWER(u.email) LIKE %:query%")
    List<UserEntity> searchUsers(@Param("query") String query, org.springframework.data.domain.Pageable pageable);

    @Query("SELECT u FROM UserEntity u WHERE LOWER(u.email) LIKE %:keyword% OR LOWER(u.name) LIKE %:keyword%")
    List<UserEntity> searchMentions(@Param("keyword") String keyword);
}
