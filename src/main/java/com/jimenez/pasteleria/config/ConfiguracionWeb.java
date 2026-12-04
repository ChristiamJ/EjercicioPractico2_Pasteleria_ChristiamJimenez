package com.jimenez.pasteleria.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class ConfiguracionWeb implements WebMvcConfigurer {

    @Override
    public void addViewControllers(ViewControllerRegistry registro) {
        registro.addViewController("/").setViewName("inicio");
        registro.addViewController("/index").setViewName("inicio");
        registro.addViewController("/login").setViewName("login");
        registro.addViewController("/acceso_denegado").setViewName("acceso_denegado");
    }
}
