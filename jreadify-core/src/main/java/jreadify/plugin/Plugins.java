package jreadify.plugin;

import jreadify.domain.Ebook;

import java.util.List;
import java.util.ServiceLoader;

public class Plugins {

    private final List<AfterRenderPlugin> afterRenderPlugins;
    private final List<AfterGeneratePlugin> afterGeneratePlugins;

    public Plugins(List<AfterRenderPlugin> afterRenderPlugins, List<AfterGeneratePlugin> afterGeneratePlugins) {
        this.afterRenderPlugins = List.copyOf(afterRenderPlugins);
        this.afterGeneratePlugins = List.copyOf(afterGeneratePlugins);
    }

    public static Plugins loadFromClasspath() {
        List<AfterRenderPlugin> renderPlugins = ServiceLoader.load(AfterRenderPlugin.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        List<AfterGeneratePlugin> generatePlugins = ServiceLoader.load(AfterGeneratePlugin.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();

        return new Plugins(renderPlugins, generatePlugins);
    }

    public String rendered(String html) {
        String currentHtml = html;
        for (AfterRenderPlugin plugin : afterRenderPlugins) {
            currentHtml = plugin.afterRender(currentHtml);
        }
        return currentHtml;
    }

    public void generated(Ebook ebook) {
        for (AfterGeneratePlugin plugin : afterGeneratePlugins) {
            plugin.afterGenerate(ebook);
        }
    }
}
