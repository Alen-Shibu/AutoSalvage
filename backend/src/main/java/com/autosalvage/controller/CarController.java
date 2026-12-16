package com.autosalvage.controller;
import com.autosalvage.entity.Car;import com.autosalvage.dto.CarRequest;import com.autosalvage.service.CarService;import com.autosalvage.service.InspectionService;import jakarta.validation.Valid;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/cars") public class CarController{
 private final CarService service;private final InspectionService inspections;public CarController(CarService service,InspectionService inspections){this.service=service;this.inspections=inspections;}
 @GetMapping public List<Car> available(@RequestParam(required=false) String search,@RequestParam(required=false) String fuel,@RequestParam(required=false) String transmission,@RequestParam(required=false) Long minPrice,@RequestParam(required=false) Long maxPrice,@RequestParam(required=false) String sort){return service.search(search,fuel,transmission,minPrice,maxPrice,sort);}
 @GetMapping("/{id}") public Car get(@PathVariable Long id){return service.get(id);}
 @GetMapping("/my") public List<Car> mine(){return service.mine(AuthController.currentId());}
 @PostMapping public Car create(@Valid @RequestBody CarRequest request){return service.create(request,AuthController.currentId());}
 @PutMapping("/{id}") public Car update(@PathVariable Long id,@Valid @RequestBody CarRequest request){return service.update(id,request,AuthController.currentId());}
 @DeleteMapping("/{id}") public void delete(@PathVariable Long id){service.delete(id,AuthController.currentId());}
 @PatchMapping("/{id}/sold") public Car sold(@PathVariable Long id){Car car=service.get(id);if(!car.getSeller().getId().equals(AuthController.currentId()))throw new SecurityException("Only the seller can update this car");car.setStatus(Car.Status.SOLD);inspections.cancelForSoldCar(id);return car;}
}
