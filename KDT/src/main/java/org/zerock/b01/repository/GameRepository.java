package org.zerock.b01.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.zerock.b01.domain.Game;

public interface GameRepository extends JpaRepository<Game, String> {
}
