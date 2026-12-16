package com.autosalvage.service;
import com.autosalvage.entity.*;import com.autosalvage.repository.*;import org.springframework.stereotype.Service;import org.springframework.transaction.annotation.Transactional;import java.util.List;
import com.autosalvage.dto.CarRequest;
@Service public class CarService{
 private final CarRepository cars;private final UserRepository users;
 public CarService(CarRepository cars,UserRepository users){this.cars=cars;this.users=users;}
 public List<Car> available(){return cars.findByArchivedFalseAndStatus(Car.Status.AVAILABLE);}
 public Car get(Long id){return cars.findById(id).filter(c->!c.isArchived()).orElseThrow(()->new IllegalArgumentException("Car not found"));}
 public List<Car> mine(Long sellerId){return cars.findBySellerIdAndArchivedFalse(sellerId);}
 public Car create(CarRequest data,Long sellerId){Car car=new Car(data.title(),data.brand(),data.year(),data.price(),data.fuelType(),data.transmission(),data.kilometersDriven(),data.location(),data.description(),data.imageUrl(),users.findById(sellerId).orElseThrow());return cars.save(car);}
 @Transactional public Car update(Long id,CarRequest data,Long userId){Car car=get(id);if(!car.getSeller().getId().equals(userId))throw new SecurityException("Only the seller can edit this car");car.update(data.title(),data.brand(),data.year(),data.price(),data.fuelType(),data.transmission(),data.kilometersDriven(),data.location(),data.description(),data.imageUrl());return car;}
 @Transactional public void delete(Long id,Long userId){Car car=get(id);if(!car.getSeller().getId().equals(userId))throw new SecurityException("Only the seller can delete this car");car.archive();}
}
