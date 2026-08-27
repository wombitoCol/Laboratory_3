package edu.eci.arsw.blueprints.entity;

import edu.eci.arsw.blueprints.model.Point;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Entity
@Table (name = "blueprints")
@Data
@Getter
@Setter
@NoArgsConstructor

public class BlueprintEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "blueprintId")
    private int blueprintId;

    @Column
    private String name;

    @Column
    private String author;

    @OneToMany
    @JoinColumn(name = "blueprint_id", referencedColumnName = "blueprintId")
    private List<PointEntity> points;

}
