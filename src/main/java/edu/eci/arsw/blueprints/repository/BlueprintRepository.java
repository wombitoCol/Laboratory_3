package edu.eci.arsw.blueprints.repository;

import edu.eci.arsw.blueprints.entity.BlueprintEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;

public interface BlueprintRepository extends JpaRepository<BlueprintEntity, Integer> {
    Optional<BlueprintEntity> findByAuthorAndName(String author, String name);
    List<BlueprintEntity> findByAuthor(String author);
}
