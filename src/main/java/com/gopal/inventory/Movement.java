package com.gopal.inventory;
import jakarta.persistence.*;
@Entity public class Movement { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long productId; public String kind; public int quantity; public java.time.LocalDate day; }
