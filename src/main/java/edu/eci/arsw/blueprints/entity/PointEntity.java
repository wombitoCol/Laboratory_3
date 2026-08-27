package edu.eci.arsw.blueprints.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "point")
@Data
@Getter
@Setter
@NoArgsConstructor

public class PointEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "pointId")
    private int pointId;

    @Column
    private int x;

    @Column
    private int y;

}
