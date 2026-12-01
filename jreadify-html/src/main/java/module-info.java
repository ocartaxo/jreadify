module jreadify.html {
    requires jreadify.core;

    provides jreadify.application.EbookAssembler
            with jreadify.html.HTMLAssembler;
}
