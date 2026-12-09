package com.library.userservice.controller;
import com.library.userservice.model.LibraryUser; import com.library.userservice.repository.UserRepository;
import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import java.util.*;
@RestController @RequestMapping("/users") public class UserController {
 private final UserRepository repo; public UserController(UserRepository r){repo=r;}
 @GetMapping public List<LibraryUser> all(){return repo.findAll();}
 @GetMapping("/{id}") public ResponseEntity<LibraryUser> one(@PathVariable Long id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @PostMapping public ResponseEntity<?> create(@RequestBody Map<String,String> x){String n=x.get("name"),e=x.get("email");if(n==null||n.isBlank()||e==null||e.isBlank())return ResponseEntity.badRequest().body(Map.of("error","name and email are required"));e=e.trim().toLowerCase();if(repo.existsByEmail(e))return ResponseEntity.status(409).body(Map.of("error","email already exists"));LibraryUser u=new LibraryUser();u.setName(n.trim());u.setEmail(e);return ResponseEntity.status(201).body(repo.save(u));}
 @PutMapping("/{id}") public ResponseEntity<?> update(@PathVariable Long id,@RequestBody Map<String,String>x){return repo.findById(id).map(u->{if(x.get("name")!=null&&!x.get("name").isBlank())u.setName(x.get("name").trim());if(x.get("email")!=null&&!x.get("email").isBlank())u.setEmail(x.get("email").trim().toLowerCase());return ResponseEntity.ok(repo.save(u));}).orElse(ResponseEntity.notFound().build());}
 @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id){if(!repo.existsById(id))return ResponseEntity.notFound().build();repo.deleteById(id);return ResponseEntity.noContent().build();}
 @GetMapping("/health") public Map<String,String> health(){repo.count();return Map.of("service","user-service","status","ok","database","ok");}
}
