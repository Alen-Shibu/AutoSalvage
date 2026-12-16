package com.autosalvage.controller;
import com.autosalvage.entity.Car;import com.autosalvage.service.CarService;import org.springframework.web.bind.annotation.*;import java.util.List;
@RestController @RequestMapping("/api/cars") public class CarController{
 private final CarService service;public CarController(CarService service){this.service=service;}
 @GetMapping public List<Car> available(){return service.available();}
 @GetMapping("/{id}") public Car get(@PathVariable Long id){return service.get(id);}
}
