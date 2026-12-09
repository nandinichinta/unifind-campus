package com.campus.unifind.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity
public class Claim {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(optional=false) private Item item;
 @Column(nullable=false) private String claimantName;
 @Column(nullable=false) private String claimantEmail;
 @Column(nullable=false,length=1200) private String proof;
 @Column(nullable=false) private String status="PENDING";
 private LocalDateTime createdAt=LocalDateTime.now();
 protected Claim(){}
 public Claim(Item item,String name,String email,String proof){this.item=item;claimantName=name;claimantEmail=email;this.proof=proof;}
 public Long getId(){return id;} public Item getItem(){return item;} public String getClaimantName(){return claimantName;} public String getClaimantEmail(){return claimantEmail;} public String getProof(){return proof;} public String getStatus(){return status;} public LocalDateTime getCreatedAt(){return createdAt;} public void setStatus(String s){status=s;}
}
