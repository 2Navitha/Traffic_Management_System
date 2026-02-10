package com.example.demo.Repository;

import com.example.demo.entity.Intersection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface IntersectionRepository extends JpaRepository<Intersection, Long> {
    List<Intersection> findByIsPausedFalse();
    List<Intersection> findByIsForcedTrue();
}