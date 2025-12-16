package com.ssg.gallery.block.entity;

import jakarta.persistence.*;
import lombok.Getter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Getter
@Entity
@Table(name = "blocks")
public class Block {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // SHA-256 해시값 길이 64, 중복 방지
    @Column(length = 64, nullable = false, unique = true)
    private String tokenHash;

    @Column(nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime created;

    public Block() {
    }

    public Block(String tokenHash) {
        this.tokenHash = tokenHash;
    }
}
