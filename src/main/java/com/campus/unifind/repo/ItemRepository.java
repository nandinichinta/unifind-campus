package com.campus.unifind.repo;
import com.campus.unifind.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ItemRepository extends JpaRepository<Item,Long>{ List<Item> findByStatusOrderByCreatedAtDesc(String status); List<Item> findAllByOrderByCreatedAtDesc(); List<Item> findByTypeAndStatus(String type,String status); }
