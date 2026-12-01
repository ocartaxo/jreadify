module jreadify.core {
    requires org.commonmark;

    exports jreadify.application;
    exports jreadify.domain;
    exports jreadify.plugin;

    uses jreadify.application.EbookAssembler;
    uses jreadify.application.MarkdownRenderer;
    uses jreadify.plugin.AfterRenderPlugin;
    uses jreadify.plugin.AfterGeneratePlugin;

    provides jreadify.application.MarkdownRenderer
            with jreadify.md.MD2HtmlRender;
}
