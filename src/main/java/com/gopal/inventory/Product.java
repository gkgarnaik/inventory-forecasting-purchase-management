package com.gopal.inventory;
import jakarta.persistence.*;
@Entity public class Product { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; @Column(unique=true,nullable=false) public String sku; public String name; public int stock; public int reorderLevel; public Long supplierId; }
