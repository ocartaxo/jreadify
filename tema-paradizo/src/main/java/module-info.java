module br.com.paradizo.tema {
    requires jreadify.core;
    requires org.jsoup;

    provides jreadify.plugin.AfterRenderPlugin
            with br.com.paradizo.tema.Paradizo;
}
