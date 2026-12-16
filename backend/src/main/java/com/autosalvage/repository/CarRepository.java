package com.autosalvage.repository;
import com.autosalvage.entity.Car;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
public interface CarRepository extends JpaRepository<Car,Long>{ List<Car> findByArchivedFalseAndStatus(Car.Status status); List<Car> findBySellerIdAndArchivedFalse(Long sellerId); }
