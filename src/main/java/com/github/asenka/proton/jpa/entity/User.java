package com.github.asenka.proton.jpa.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.BatchSize;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class User {

    /**
     * Valeur recommandée : Généralement entre <b>10 et 50</b> :
     *  <br> - Trop petit (< 10) : Vous obtenez trop de requêtes SQL, ce qui augmente la latence réseau
     *         et la charge sur la base de données.
     *  <br> - Trop grand (> 50 ou 100) : Vous risquez de saturer la mémoire (OutOfMemoryError) si les
     *         objets chargés sont lourds, ou de dépasser les limites de taille de paquet réseau de votre
     *         base de données.
     * <br><br>
     * Permet de règler le problème du "N+1"
     */
    public static final int JPA_BATCH_SIZE = 50;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false)
    private String email;

    @BatchSize(size = JPA_BATCH_SIZE)
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Article> articles = new ArrayList<>();

    @BatchSize(size = JPA_BATCH_SIZE)
    @OneToMany(mappedBy = "author", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Comment> comments = new ArrayList<>();
}
