package com.gopal.inventory;
import jakarta.persistence.*;
@Entity public class Supplier { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public String name; public String email; }
