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

    public Optional<UserEntity> findById(Long id) {
        return jpaRepository.findById(id);
    }
}
