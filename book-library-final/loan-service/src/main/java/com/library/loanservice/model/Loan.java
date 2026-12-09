package com.library.loanservice.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="loans") public class Loan {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false) private Long userId; @Column(nullable=false) private Long bookId;
 @Column(nullable=false) private Instant borrowedAt=Instant.now(); private Instant returnedAt;
 @Column(nullable=false,length=20) private String status="ACTIVE";
 public Loan(){} public Long getId(){return id;} public void setId(Long v){id=v;} public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;} public Long getBookId(){return bookId;} public void setBookId(Long v){bookId=v;} public Instant getBorrowedAt(){return borrowedAt;} public void setBorrowedAt(Instant v){borrowedAt=v;} public Instant getReturnedAt(){return returnedAt;} public void setReturnedAt(Instant v){returnedAt=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
