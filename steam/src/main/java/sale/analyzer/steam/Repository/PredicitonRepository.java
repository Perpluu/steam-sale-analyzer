package sale.analyzer.steam.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import sale.analyzer.steam.Model.Prediciton;

public interface PredicitonRepository extends JpaRepository<Prediciton, Long>{
}
