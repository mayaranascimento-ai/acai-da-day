package projeto.acaidaday.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers("/api/loja/**")
            )
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/cardapio", "/cadastro", "/login", "/api/loja/status", "/css/**", "/js/**", "/img/**").permitAll()
                .requestMatchers("/api/loja/alternar").hasAnyRole("ADMIN", "ATENDENTE")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/painel/**").hasAnyRole("ADMIN", "ATENDENTE")
                .requestMatchers("/cliente/**").hasAnyRole("CLIENTE", "ADMIN", "ATENDENTE")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/redirecionar", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?logout")
                .permitAll()
            );

        return http.build();
    }
}