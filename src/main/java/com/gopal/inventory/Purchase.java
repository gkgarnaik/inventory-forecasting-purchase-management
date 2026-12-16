package com.gopal.inventory;
import jakarta.persistence.*;
@Entity public class Purchase { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id; public Long productId; public Long supplierId; public int quantity; public String status="OPEN"; }
