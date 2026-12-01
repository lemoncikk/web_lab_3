package config;

import jakarta.annotation.PostConstruct;
import jakarta.ejb.DependsOn;
import jakarta.ejb.Singleton;
import jakarta.ejb.Startup;
import jakarta.inject.Inject;
import service.UserService;

import java.util.logging.Logger;

@Singleton
@Startup
@DependsOn("DatabaseMigration")
public class AdminSeeder {

    private static final Logger LOG = Logger.getLogger(AdminSeeder.class.getName());

    @Inject
    private UserService users;

    @PostConstruct
    void seed() {
        String password = System.getProperty("lab3.admin.password");
        if (password == null || password.isBlank()) {
            LOG.warning("Свойство lab3.admin.password не задано: администратор не создан");
            return;
        }
        users.ensureAdmin(password);
    }
}