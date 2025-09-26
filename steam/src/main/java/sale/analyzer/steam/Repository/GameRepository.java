package sale.analyzer.steam.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import sale.analyzer.steam.Model.Games;

public interface GameRepository extends JpaRepository<Games,Long>{
    List<Games> findByNameContainingIgnoreCase(String name);
}
