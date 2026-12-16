package com.autosalvage.repository;

import com.autosalvage.entity.Car;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CarRepository extends JpaRepository<Car, Long> {
    @Query("""
            select car from Car car
            where car.archived = false
              and car.status = :status
              and (:term is null or lower(car.title) like lower(concat('%', :term, '%'))
                   or lower(car.brand) like lower(concat('%', :term, '%'))
                   or lower(car.location) like lower(concat('%', :term, '%')))
              and (:fuel is null or car.fuelType = :fuel)
              and (:transmission is null or car.transmission = :transmission)
              and (:minPrice is null or car.price >= :minPrice)
              and (:maxPrice is null or car.price <= :maxPrice)
            """)
    List<Car> search(
            @Param("term") String term,
            @Param("fuel") String fuel,
            @Param("transmission") String transmission,
            @Param("minPrice") Long minPrice,
            @Param("maxPrice") Long maxPrice,
            @Param("status") Car.Status status,
            Sort sort);

    List<Car> findBySellerIdAndArchivedFalse(Long sellerId);
}
