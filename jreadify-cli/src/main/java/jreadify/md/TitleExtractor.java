package jreadify.md;

import jreadify.domain.Chapter;
import org.commonmark.node.AbstractVisitor;
import org.commonmark.node.Code;
import org.commonmark.node.Heading;
import org.commonmark.node.Text;

class TitleExtractor extends AbstractVisitor {

    private final Chapter chapter;

    TitleExtractor(Chapter chapter) {
        this.chapter = chapter;
    }

    @Override
    public void visit(Heading heading) {
        if (heading.getLevel() == 1) {
            StringBuilder title = new StringBuilder();
            heading.accept(new AbstractVisitor() {
                @Override
                public void visit(Text text) {
                    title.append(text.getLiteral());
                }

                @Override
                public void visit(Code code) {
                    title.append(code.getLiteral());
                }
            });
            chapter.setTitle(title.toString());
        }
    }
}
