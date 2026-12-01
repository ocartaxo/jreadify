module jreadify.epub {
    requires jreadify.core;
    requires epublib.core;
    requires kxml2;
    requires java.xml;

    provides jreadify.application.EbookAssembler
            with jreadify.epub.EPUBAssembler;
}
