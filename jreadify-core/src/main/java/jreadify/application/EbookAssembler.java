package jreadify.application;

import jreadify.domain.Ebook;
import jreadify.domain.EbookFormat;

import java.util.List;
import java.util.ServiceLoader;

public interface EbookAssembler {

    void assemble(Ebook ebook);

    boolean accept(EbookFormat format);

    static List<EbookAssembler> loadFromClasspath() {
        return ServiceLoader.load(EbookAssembler.class)
                .stream()
                .map(ServiceLoader.Provider::get)
                .toList();
    }
}
