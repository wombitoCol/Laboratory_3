package edu.eci.arsw.blueprints.persistence;

import edu.eci.arsw.blueprints.entity.BlueprintEntity;
import edu.eci.arsw.blueprints.entity.PointEntity;
import edu.eci.arsw.blueprints.model.Blueprint;
import edu.eci.arsw.blueprints.model.Point;
import edu.eci.arsw.blueprints.repository.BlueprintRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Repository
@Transactional
public class PostgresBlueprintPersistence implements BlueprintPersistence {

    private final BlueprintRepository repository;

    public PostgresBlueprintPersistence(BlueprintRepository repository) {
        this.repository = repository;
    }

    @Override
    public void saveBlueprint(Blueprint bp) throws BlueprintPersistenceException {
        if (repository.findByAuthorAndName(bp.getAuthor(), bp.getName()).isPresent()) {
            throw new BlueprintPersistenceException(
                    "Blueprint ya existe: " + bp.getAuthor() + "/" + bp.getName());
        }
        repository.save(toEntity(bp));
    }

    @Override
    public Blueprint getBlueprint(String author, String name) throws BlueprintNotFoundException {
        BlueprintEntity entity = repository.findByAuthorAndName(author, name)
                .orElseThrow(() -> new BlueprintNotFoundException(
                        "No existe blueprint: " + author + "/" + name));
        return toDomain(entity);
    }

    @Override
    public Set<Blueprint> getBlueprintsByAuthor(String author) throws BlueprintNotFoundException {
        List<BlueprintEntity> entities = repository.findByAuthor(author);
        if (entities.isEmpty()) {
            throw new BlueprintNotFoundException("No hay blueprints del autor: " + author);
        }
        return entities.stream().map(this::toDomain).collect(Collectors.toSet());
    }

    @Override
    public Set<Blueprint> getAllBlueprints() {
        return repository.findAll().stream().map(this::toDomain).collect(Collectors.toSet());
    }

    @Override
    public void addPoint(String author, String name, int x, int y) throws BlueprintNotFoundException {
        BlueprintEntity entity = repository.findByAuthorAndName(author, name)
                .orElseThrow(() -> new BlueprintNotFoundException(
                        "No existe blueprint: " + author + "/" + name));
        PointEntity point = new PointEntity();
        point.setX(x);
        point.setY(y);
        entity.getPoints().add(point);
        repository.save(entity);
    }

    private BlueprintEntity toEntity(Blueprint bp) {
        BlueprintEntity entity = new BlueprintEntity();
        entity.setAuthor(bp.getAuthor());
        entity.setName(bp.getName());
        List<PointEntity> points = new ArrayList<>();
        for (Point p : bp.getPoints()) {
            PointEntity pe = new PointEntity();
            pe.setX(p.x());
            pe.setY(p.y());
            points.add(pe);
        }
        entity.setPoints(points);
        return entity;
    }

    private Blueprint toDomain(BlueprintEntity entity) {
        List<Point> points = new ArrayList<>();
        for (PointEntity pe : entity.getPoints()) {
            points.add(new Point(pe.getX(), pe.getY()));
        }
        return new Blueprint(entity.getAuthor(), entity.getName(), points);
    }
}
