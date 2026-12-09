package com.library.userservice.model;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="library_users") public class LibraryUser {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=160) private String name;
 @Column(nullable=false,unique=true,length=200) private String email;
 @Column(name="created_at") private Instant createdAt=Instant.now();
 public LibraryUser(){} public Long getId(){return id;} public void setId(Long v){id=v;} public String getName(){return name;} public void setName(String v){name=v;} public String getEmail(){return email;} public void setEmail(String v){email=v;} public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){createdAt=v;}
}
