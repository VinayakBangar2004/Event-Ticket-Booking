package com.eventbooking.config;
import com.eventbooking.entity.AppUser;
import com.eventbooking.enums.UserRole;
import com.eventbooking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;
@Configuration public class AdminBootstrap {
 @Bean CommandLineRunner bootstrapAdmin(UserRepository users,PasswordEncoder encoder,@Value("${ADMIN_EMAIL:}") String email,@Value("${ADMIN_PASSWORD:}") String password,@Value("${ADMIN_FULL_NAME:Assessment Admin}") String fullName){return args->{if(email.isBlank()&&password.isBlank())return;if(email.isBlank()||password.length()<16)throw new IllegalStateException("Set both ADMIN_EMAIL and ADMIN_PASSWORD (at least 16 characters) to bootstrap an administrator.");if(!users.existsByEmailIgnoreCase(email))users.save(new AppUser(fullName,email.toLowerCase(),encoder.encode(password),UserRole.ADMIN));};}
}
