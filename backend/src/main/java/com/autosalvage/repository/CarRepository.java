package com.autosalvage.repository;
import com.autosalvage.entity.Car;import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;
import org.springframework.data.jpa.repository.Query;import org.springframework.data.repository.query.Param;import org.springframework.data.domain.Sort;
public interface CarRepository extends JpaRepository<Car,Long>{
 @Query("select c from Car c where c.archived=false and c.status=:status and (:term is null or lower(c.title) like lower(concat('%',:term,'%')) or lower(c.brand) like lower(concat('%',:term,'%')) or lower(c.location) like lower(concat('%',:term,'%'))) and (:fuel is null or c.fuelType=:fuel) and (:transmission is null or c.transmission=:transmission) and (:minPrice is null or c.price>=:minPrice) and (:maxPrice is null or c.price<=:maxPrice)")
 List<Car> search(@Param("term") String term,@Param("fuel") String fuel,@Param("transmission") String transmission,@Param("minPrice") Long minPrice,@Param("maxPrice") Long maxPrice,@Param("status") Car.Status status,Sort sort);
 List<Car> findByArchivedFalseAndStatus(Car.Status status); List<Car> findBySellerIdAndArchivedFalse(Long sellerId);
}
