package com.example.practice.entities;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Date;

@Entity
@Table(name = "otps")
@NoArgsConstructor
@Data
public class Otp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id ;


    private boolean invalid ;



    @Column(nullable = false)
    private String value;

    @JsonBackReference
    @Column(nullable = false , unique = true)
    private String notificationId;



    @Column(nullable = false)
    private LocalDateTime created_at  ;


    @Column(nullable = false)
    private LocalDateTime expires_at ;



    private int tries ;


    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}
