module jreadify.pdf {
    requires jreadify.core;
    requires html2pdf;
    requires kernel;
    requires layout;
    requires java.xml;
    requires java.desktop;

    provides jreadify.application.EbookAssembler
            with jreadify.pdf.PDFAssembler;
}
