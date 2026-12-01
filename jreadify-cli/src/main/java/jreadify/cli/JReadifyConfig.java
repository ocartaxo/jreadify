package jreadify.cli;

import jreadify.plugin.Plugins;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class JReadifyConfig {

    @Bean
    Plugins plugins() {
        return Plugins.loadFromClasspath();
    }
}
