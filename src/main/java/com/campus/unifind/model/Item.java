package com.campus.unifind.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
public class Item {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false,length=1800) private String description;
    @Column(nullable=false) private String category;
    @Column(nullable=false) private String location;
    @Column(nullable=false) private LocalDate incidentDate;
    @Column(nullable=false) private String type;
    @Column(nullable=false) private String ownerName;
    @Column(nullable=false) private String ownerEmail;
    private String imageUrl;
    @Column(nullable=false) private String status="OPEN";
    private LocalDateTime createdAt=LocalDateTime.now();
    @Column(length=1000) private String aiSummary;
    protected Item() {}
    public Item(String title,String description,String category,String location,LocalDate incidentDate,String type,String ownerName,String ownerEmail,String imageUrl,String aiSummary){this.title=title;this.description=description;this.category=category;this.location=location;this.incidentDate=incidentDate;this.type=type;this.ownerName=ownerName;this.ownerEmail=ownerEmail;this.imageUrl=imageUrl;this.aiSummary=aiSummary;}
    public Long getId(){return id;} public String getTitle(){return title;} public String getDescription(){return description;} public String getCategory(){return category;} public String getLocation(){return location;} public LocalDate getIncidentDate(){return incidentDate;} public String getType(){return type;} public String getOwnerName(){return ownerName;} public String getOwnerEmail(){return ownerEmail;} public String getImageUrl(){return imageUrl;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;} public String getAiSummary(){return aiSummary;}
    public void setCategory(String v){category=v;} public void setAiSummary(String v){aiSummary=v;} public void setStatus(String v){status=v;}
}
