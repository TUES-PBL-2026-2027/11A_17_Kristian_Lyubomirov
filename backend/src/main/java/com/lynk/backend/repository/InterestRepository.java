package com.lynk.backend.repository;
import com.lynk.backend.model.Interest;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface InterestRepository extends JpaRepository<Interest, Integer> { List<Interest> findAllByOrderByCategoryAscNameAsc(); }
