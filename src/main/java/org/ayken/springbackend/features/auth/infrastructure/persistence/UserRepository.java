package org.ayken.springbackend.features.auth.infrastructure.persistence;


import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;


@Repository
public class UserRepository {

    private final JpaUserRepository jpaRepository;

    UserRepository(JpaUserRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    public Optional<UserEntity> findByEmail(String email) {
        return jpaRepository.findByEmail(email);
    }

    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }

    public UserEntity save(UserEntity entity) {
        return jpaRepository.save(entity);
    }

    public List<UserEntity> findAll() {
        return jpaRepository.findAll();
    }

    public List<UserEntity> findAllById(List<Long> ids) {
        return jpaRepository.findAllById(ids);
    }

    public Optional<UserEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }

    public List<UserEntity> searchUsers(String query, int limit) {
        return jpaRepository.searchUsers(query.toLowerCase(), org.springframework.data.domain.PageRequest.of(0, limit));
    }

    public List<UserEntity> searchMentions(String keyword) {
        return jpaRepository.searchMentions(keyword.toLowerCase());
    }
}
