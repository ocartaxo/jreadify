package jreadify.plugin;

import jreadify.domain.Ebook;

public interface AfterGeneratePlugin {

    void afterGenerate(Ebook ebook);
}
