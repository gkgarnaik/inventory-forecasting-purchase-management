package com.gopal.inventory;
import java.time.*; import java.util.*; import jakarta.validation.Valid; import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value; import org.springframework.boot.CommandLineRunner; import org.springframework.context.annotation.Bean; import org.springframework.http.HttpStatus; import org.springframework.security.crypto.password.PasswordEncoder; import org.springframework.security.oauth2.jwt.*; import org.springframework.security.oauth2.jose.jws.MacAlgorithm; import org.springframework.web.bind.annotation.*; import org.springframework.web.server.ResponseStatusException; import org.springframework.transaction.annotation.Transactional; import org.springframework.dao.DataIntegrityViolationException;
@RestController @RequestMapping("/api") public class Api {
 final Accounts users; final Products products; final Suppliers suppliers; final Movements movements; final Purchases purchases; final PasswordEncoder passwords; final JwtEncoder jwt;
 Api(Accounts u,Products p,Suppliers s,Movements m,Purchases o,PasswordEncoder pw,JwtEncoder j){users=u;products=p;suppliers=s;movements=m;purchases=o;passwords=pw;jwt=j;}
 record Credentials(@Email @NotBlank String email,@NotBlank @Size(min=8,max=64) String password){}
 record SupplierInput(@NotBlank @Size(max=120) String name,@Email @NotBlank String email){}
 record ProductInput(@NotBlank @Size(max=60) String sku,@NotBlank @Size(max=120) String name,@Min(0) @Max(1000000) int reorderLevel,@NotNull Long supplierId){}
 record Quantity(@Min(1) @Max(1000000) int quantity){}
 String email(String e){return e.trim().toLowerCase(Locale.ROOT);}
 ResponseStatusException error(HttpStatus s,String m){return new ResponseStatusException(s,m);}
 void create(String e,String p,String r){Account a=new Account();a.email=email(e);a.passwordHash=passwords.encode(p);a.role=r;users.save(a);}
 @Bean CommandLineRunner seed(@Value("${app.admin.password}") String a,@Value("${app.staff.password}") String s){return args->{if(a.length()<8||s.length()<8)throw new IllegalArgumentException("Passwords need 8 characters");if(users.findByEmail("admin@example.com").isEmpty())create("admin@example.com",a,"ADMIN");if(users.findByEmail("staff@example.com").isEmpty())create("staff@example.com",s,"STAFF");};}
 @PostMapping("/auth/login") Map<String,String> login(@Valid @RequestBody Credentials c){Account a=users.findByEmail(email(c.email())).orElseThrow(()->error(HttpStatus.UNAUTHORIZED,"Invalid credentials"));if(!passwords.matches(c.password(),a.passwordHash))throw error(HttpStatus.UNAUTHORIZED,"Invalid credentials");Instant now=Instant.now();String token=jwt.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(),JwtClaimsSet.builder().subject(a.email).issuedAt(now).expiresAt(now.plusSeconds(3600)).claim("role",a.role).build())).getTokenValue();return Map.of("token",token,"role",a.role,"email",a.email);}
 @GetMapping("/products") List<Product> products(){return products.findAll();}
 @GetMapping("/suppliers") List<Supplier> suppliers(){return suppliers.findAll();}
 @GetMapping("/movements") List<Movement> movements(){return movements.findAll();}
 @GetMapping("/purchases") List<Purchase> purchases(){return purchases.findAll();}
 @PostMapping("/admin/suppliers") Supplier supplier(@Valid @RequestBody SupplierInput i){Supplier s=new Supplier();s.name=i.name();s.email=i.email();return suppliers.save(s);}
 @PostMapping("/admin/products") Product product(@Valid @RequestBody ProductInput i){if(!suppliers.existsById(i.supplierId()))throw error(HttpStatus.BAD_REQUEST,"Unknown supplier");Product p=new Product();p.sku=i.sku();p.name=i.name();p.reorderLevel=i.reorderLevel();p.supplierId=i.supplierId();return products.save(p);}
 Product lock(Long id){return products.locked(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Unknown product"));}
 void move(Product p,int q,String kind){long next=(long)p.stock+(kind.equals("OUT")?-q:q);if(next<0||next>Integer.MAX_VALUE)throw error(HttpStatus.CONFLICT,"Invalid stock balance");p.stock=(int)next;products.save(p);Movement m=new Movement();m.productId=p.id;m.quantity=q;m.kind=kind;m.day=LocalDate.now();movements.save(m);}
 @Transactional @PostMapping("/staff/products/{id}/{kind}") Product stock(@PathVariable Long id,@PathVariable String kind,@Valid @RequestBody Quantity q){if(!Set.of("IN","OUT").contains(kind))throw error(HttpStatus.BAD_REQUEST,"Invalid movement");Product p=lock(id);move(p,q.quantity(),kind);return p;}
 @Transactional @PostMapping("/admin/products/{id}/purchase") Purchase order(@PathVariable Long id,@Valid @RequestBody Quantity q){Product p=lock(id);Purchase o=new Purchase();o.productId=id;o.supplierId=p.supplierId;o.quantity=q.quantity();return purchases.save(o);}
 @Transactional @PostMapping("/admin/purchases/{id}/receive") Purchase receive(@PathVariable Long id){Purchase o=purchases.locked(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Unknown order"));if(!o.status.equals("OPEN"))throw error(HttpStatus.CONFLICT,"Already received");move(lock(o.productId),o.quantity,"IN");o.status="RECEIVED";return purchases.save(o);}
 static long forecast(long sold){return Math.round(sold*7.0/30);}
 @GetMapping("/forecast") List<Map<String,Object>> forecast(){return products.findAll().stream().map(p->{long sold=movements.findByProductId(p.id).stream().filter(m->m.kind.equals("OUT")&&!m.day.isBefore(LocalDate.now().minusDays(29))).mapToLong(m->m.quantity).sum();long f=forecast(sold);return Map.<String,Object>of("id",p.id,"name",p.name,"stock",p.stock,"sold30",sold,"forecast7",f,"lowStock",p.stock<=p.reorderLevel,"suggestedPurchase",Math.max(0,f+p.reorderLevel-p.stock));}).toList();}
 @ExceptionHandler(DataIntegrityViolationException.class) @ResponseStatus(HttpStatus.CONFLICT) Map<String,String> conflict(){return Map.of("message","Duplicate or conflicting record");}
}
