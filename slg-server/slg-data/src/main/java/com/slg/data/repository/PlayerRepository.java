package com.slg.data.repository;
import com.slg.data.entity.PlayerEntity;
import org.springframework.data.jpa.repository.JpaRepository;
public interface PlayerRepository extends JpaRepository<PlayerEntity, String> {}
