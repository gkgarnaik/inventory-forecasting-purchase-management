package com.gopal.inventory;
import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import jakarta.persistence.LockModeType; import java.util.*;
interface Accounts extends JpaRepository<Account,Long>{Optional<Account> findByEmail(String email);}
interface Products extends JpaRepository<Product,Long>{@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Product p where p.id=:id") Optional<Product> locked(@Param("id") Long id);}
interface Suppliers extends JpaRepository<Supplier,Long>{}
interface Movements extends JpaRepository<Movement,Long>{List<Movement> findByProductId(Long id);}
interface Purchases extends JpaRepository<Purchase,Long>{@Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select p from Purchase p where p.id=:id") Optional<Purchase> locked(@Param("id") Long id);}
