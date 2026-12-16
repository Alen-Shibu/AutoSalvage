package com.autosalvage.entity;
import jakarta.persistence.*;import java.time.LocalDate;
@Entity @Table(name="inspection_bookings")
public class InspectionBooking{
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;
 @ManyToOne(optional=false)private Car car;@ManyToOne(optional=false)private User buyer;
 @Column(name="inspection_date",nullable=false)private LocalDate inspectionDate;
 @Column(name="time_slot",nullable=false)private String timeSlot;
 @Enumerated(EnumType.STRING)private Status status=Status.PENDING;
 public enum Status{PENDING,CONFIRMED,CANCELLED}
 protected InspectionBooking(){}public InspectionBooking(Car car,User buyer,LocalDate date,String slot){this.car=car;this.buyer=buyer;this.inspectionDate=date;this.timeSlot=slot;}
 public Long getId(){return id;}public Car getCar(){return car;}public User getBuyer(){return buyer;}public LocalDate getInspectionDate(){return inspectionDate;}public String getTimeSlot(){return timeSlot;}public Status getStatus(){return status;}public void setStatus(Status status){this.status=status;}
}
