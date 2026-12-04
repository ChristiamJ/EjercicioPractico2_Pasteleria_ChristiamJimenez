package com.jimenez.pasteleria.config;

import com.jimenez.pasteleria.domain.RutaAcceso;
import com.jimenez.pasteleria.service.RutaAccesoService;
import java.util.List;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class ConfiguracionSeguridad {

    @Bean
    public SecurityFilterChain cadenaFiltros(HttpSecurity http, RutaAccesoService rutaService)
            throws Exception {

        List<RutaAcceso> rutas = rutaService.listar();

        http.authorizeHttpRequests(peticiones -> {
            for (RutaAcceso ruta : rutas) {
                if (ruta.isRequiereRol()) {
                    peticiones.requestMatchers(ruta.getPatron()).hasRole(ruta.getRol().getNombre());
                } else {
                    peticiones.requestMatchers(ruta.getPatron()).permitAll();
                }
            }
            peticiones.anyRequest().authenticated();
        });

        http.formLogin(formulario -> formulario
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(salida -> salida
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(excepciones -> excepciones
                .accessDeniedPage("/acceso_denegado")
        ).headers(cabeceras -> cabeceras
                .frameOptions(marcos -> marcos.sameOrigin())
        );

        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorClaves() {
        return new BCryptPasswordEncoder();
    }
}
