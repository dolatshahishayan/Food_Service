package ir.bahmansabz.food_service.service.admin;

import ir.bahmansabz.food_service.model.Admin;

public interface AdminService {
    Admin save(Admin admin);

    long count();

    void deleteAll();
}
