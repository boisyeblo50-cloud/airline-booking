package com.portfolio.airlinebooking.user.bootstrap;

import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.portfolio.airlinebooking.user.config.BootstrapAdminProperties;
import com.portfolio.airlinebooking.user.entity.Role;
import com.portfolio.airlinebooking.user.entity.User;
import com.portfolio.airlinebooking.user.repository.UserRepository;

@Component // ApplicationRunner dijalankan otomatis sekali setelah aplikasi siap
@EnableConfigurationProperties(BootstrapAdminProperties.class)
public class SuperAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminInitializer.class);
    private static final int MIN_PASSWORD = 12;
    private static final int MAX_PASSWORD = 72; // batas BCrypt

    private final BootstrapAdminProperties props;
    private final UserRepository users;
    private final PasswordEncoder encoder;

    public SuperAdminInitializer(BootstrapAdminProperties props, UserRepository users,
                                 PasswordEncoder encoder) {
        this.props = props;
        this.users = users;
        this.encoder = encoder;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (users.existsByRole(Role.SUPER_ADMIN)) {
            return; // sudah ada, tidak ada yang perlu dibuat
        }
        if (isBlank(props.email()) || isBlank(props.password())) {
            log.warn("Belum ada SUPER_ADMIN dan BOOTSTRAP_ADMIN_EMAIL/PASSWORD belum diisi");
            return;
        }
        // Konfigurasi salah dibiarkan menggagalkan startup, bukan membuat akun lemah
        String email = props.email().trim().toLowerCase(Locale.ROOT);
        if (!email.contains("@")) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_EMAIL bukan alamat email");
        }
        int length = props.password().length();
        if (length < MIN_PASSWORD || length > MAX_PASSWORD) {
            throw new IllegalStateException("BOOTSTRAP_ADMIN_PASSWORD harus "
                    + MIN_PASSWORD + " sampai " + MAX_PASSWORD + " karakter");
        }
        if (users.existsByEmail(email)) {
            // Tidak mempromosikan akun yang sudah ada secara otomatis
            log.error("Email bootstrap sudah terdaftar. Gunakan email baru untuk SUPER_ADMIN");
            return;
        }
        String name = isBlank(props.fullName()) ? "Super Admin" : props.fullName().trim();
        users.save(new User(email, encoder.encode(props.password()), name, Role.SUPER_ADMIN));
        log.info("SUPER_ADMIN awal berhasil dibuat"); // email dan password sengaja tidak dicatat
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}