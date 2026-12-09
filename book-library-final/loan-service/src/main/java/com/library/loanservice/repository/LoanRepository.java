package com.library.loanservice.repository;
import com.library.loanservice.model.Loan; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface LoanRepository extends JpaRepository<Loan,Long>{List<Loan> findByUserIdOrderByBorrowedAtDesc(Long userId); boolean existsByBookIdAndStatus(Long bookId,String status);}
