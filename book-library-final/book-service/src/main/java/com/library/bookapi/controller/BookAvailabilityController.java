package com.library.bookapi.controller;
import com.library.bookapi.repository.BookRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;
@RestController @RequestMapping("/internal/books")
public class BookAvailabilityController {
 private final BookRepository repository;
 public BookAvailabilityController(BookRepository repository){this.repository=repository;}
 @PutMapping("/{id}/availability") public ResponseEntity<?> availability(@PathVariable Long id,@RequestBody Map<String,Boolean> body){
  Boolean available=body.get("available"); if(available==null)return ResponseEntity.badRequest().body(Map.of("error","available is required"));
  return repository.findById(id).map(b->{b.setAvailable(available);repository.save(b);return ResponseEntity.ok(Map.of("id",id,"available",available));}).orElse(ResponseEntity.notFound().build());
 }
}
