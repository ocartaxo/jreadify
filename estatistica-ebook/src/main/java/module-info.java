module br.com.cognitio.estatisticas {
    requires jreadify.core;
    requires org.jsoup;

    provides jreadify.plugin.AfterGeneratePlugin
            with br.com.cognitio.estatisticas.StatisticsCalculator;
}
