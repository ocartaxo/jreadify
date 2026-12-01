package jreadify.cli;

import jreadify.application.EbookAssembler;
import jreadify.application.JReadify;
import jreadify.application.MarkdownRenderer;
import jreadify.md.MD2HtmlRender;
import jreadify.plugin.Plugins;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
class JReadifyConfig {

    @Bean
    static BeanFactoryPostProcessor ebookAssemblersRegistrar() {
        return beanFactory -> EbookAssembler.loadFromClasspath()
                .forEach(assembler -> beanFactory.registerSingleton(
                        assembler.getClass().getName(), assembler));
    }

    @Bean
    Plugins plugins() {
        return Plugins.loadFromClasspath();
    }

    @Bean
    MarkdownRenderer markdownRenderer(Plugins plugins) {
        return new MD2HtmlRender(plugins);
    }

    @Bean
    JReadify jReadify(MarkdownRenderer markdownRenderer, List<EbookAssembler> ebookAssemblers, Plugins plugins) {
        return new JReadify(markdownRenderer, ebookAssemblers, plugins);
    }
}
