package com.library.userservice.repository;
import com.library.userservice.model.LibraryUser; import org.springframework.data.jpa.repository.JpaRepository;
public interface UserRepository extends JpaRepository<LibraryUser,Long>{boolean existsByEmail(String email);}
