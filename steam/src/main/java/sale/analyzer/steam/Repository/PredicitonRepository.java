package sale.analyzer.steam.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sale.analyzer.steam.Model.Prediciton;

import java.util.List;


public interface PredicitonRepository extends JpaRepository<Prediciton, Long>{
    List<Prediciton> findByGameId(Long gameId);
}
