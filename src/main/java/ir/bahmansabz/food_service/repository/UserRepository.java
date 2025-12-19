package ir.bahmansabz.food_service.repository;

import ir.bahmansabz.food_service.model.TelegramUser;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<TelegramUser,Integer>, JpaSpecificationExecutor<TelegramUser> {
}
