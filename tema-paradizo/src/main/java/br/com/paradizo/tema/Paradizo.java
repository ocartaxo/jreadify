package br.com.paradizo.tema;

import jreadify.plugin.AfterRenderPlugin;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;

public class Paradizo implements AfterRenderPlugin {

    public static final String THEME_CSS_PATH = "/theme.css";

    @Override
    public String afterRender(String chapterHtml) {
        return applyTheme(chapterHtml);
    }

    private String getCSSTheme() {
        return FileUtils.getResourceContents(THEME_CSS_PATH);
    }

    private String applyTheme(String html) {
        Document doc = Jsoup.parse(html);
        var css = getCSSTheme();
        doc.select("head").append("<style> " + css + " </style>");
        return doc.html();
    }
}
