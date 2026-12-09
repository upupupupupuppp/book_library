package com.library.loanservice.controller;
import com.library.loanservice.model.Loan; import com.library.loanservice.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Value; import org.springframework.http.*; import org.springframework.web.bind.annotation.*; import org.springframework.web.client.*;
import java.time.Instant; import java.util.*;
@RestController @RequestMapping("/loans") public class LoanController {
 private final LoanRepository repo; private final RestTemplate http;
 @Value("${services.book-url}") private String bookUrl; @Value("${services.user-url}") private String userUrl;
 public LoanController(LoanRepository r,RestTemplate h){repo=r;http=h;}
 @GetMapping public List<Loan> all(){return repo.findAll();}
 @GetMapping("/{id}") public ResponseEntity<Loan> one(@PathVariable Long id){return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());}
 @GetMapping("/user/{userId}") public List<Loan> byUser(@PathVariable Long userId){return repo.findByUserIdOrderByBorrowedAtDesc(userId);}
 @PostMapping public ResponseEntity<?> borrow(@RequestBody Map<String,Long> body){Long uid=body.get("userId"),bid=body.get("bookId");if(uid==null||bid==null)return ResponseEntity.badRequest().body(Map.of("error","userId and bookId are required"));try{
  Map user=http.getForObject(userUrl+"/users/"+uid,Map.class);if(user==null)return ResponseEntity.badRequest().body(Map.of("error","Reader does not exist"));
  Map book=http.getForObject(bookUrl+"/books/"+bid,Map.class);if(book==null)return ResponseEntity.badRequest().body(Map.of("error","Book does not exist"));
  if(!Boolean.TRUE.equals(book.get("available")))return ResponseEntity.status(409).body(Map.of("error","Book is not available"));
  if(repo.existsByBookIdAndStatus(bid,"ACTIVE"))return ResponseEntity.status(409).body(Map.of("error","Book already has an active loan"));
  http.put(bookUrl+"/internal/books/"+bid+"/availability",Map.of("available",false));
  Loan loan=new Loan();loan.setUserId(uid);loan.setBookId(bid);return ResponseEntity.status(201).body(repo.save(loan));
 }catch(HttpStatusCodeException e){return ResponseEntity.status(502).body(Map.of("error","A dependent service returned an error","details",e.getStatusCode().toString()));}catch(ResourceAccessException e){return ResponseEntity.status(503).body(Map.of("error","Book Service or User Service is unavailable"));}}
 @PutMapping("/{id}/return") public ResponseEntity<?> returnBook(@PathVariable Long id){Optional<Loan> f=repo.findById(id);if(f.isEmpty())return ResponseEntity.notFound().build();Loan loan=f.get();if("RETURNED".equals(loan.getStatus()))return ResponseEntity.status(409).body(Map.of("error","Loan is already returned"));try{http.put(bookUrl+"/internal/books/"+loan.getBookId()+"/availability",Map.of("available",true));loan.setStatus("RETURNED");loan.setReturnedAt(Instant.now());return ResponseEntity.ok(repo.save(loan));}catch(RestClientException e){return ResponseEntity.status(503).body(Map.of("error","Could not update book availability"));}}
 @GetMapping("/health") public Map<String,String> health(){repo.count();return Map.of("service","loan-service","status","ok","database","ok");}
}
