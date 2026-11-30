package dimensionalfluxminer.client.screen;

//? if >=26.1 {
import net.minecraft.client.renderer.RenderPipelines;
//?}
import dimensionalfluxminer.DimensionalFluxMiner;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
//? if >=26.1 {
import net.minecraft.client.gui.GuiGraphicsExtractor;
//?} else {
/*import net.minecraft.client.gui.GuiGraphics;
*///?}
import net.minecraft.network.chat.Component;
//? if >=26.1 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.fml.ModList;

/**
 * The guide laid out as book pages: the presentation (left) and the contents (right) open the book, then every
 * chapter starts on a left page and flows page after page; long paragraphs continue on the next page and a heading
 * never stays alone at the foot of a page.
 */
final class GuideBook {
    static final int GAP = 5;
    //? if >=26.1 {
    /** The book's own texture: its page illustrations decorate the guide. */
    static final Identifier TEXTURE = DimensionalFluxMiner.id("textures/block/guide_book.png");
    /** The mod icon (the same image as the mod list), shown on the cover page. */
    private static final Identifier ICON = DimensionalFluxMiner.id("textures/gui/guide_icon.png");
    //?} else {
    /*/^* The book's own texture: its page illustrations and the core seal decorate the guide. ^/
    static final ResourceLocation TEXTURE = DimensionalFluxMiner.id("textures/item/guide_book.png");
    *///?}

    record Placed(GuideElement element, int y, int height) {
    }

    /** {@code chapter} is -1 for the front matter and the decorated blank pages. */
    record Page(int chapter, List<Placed> elements) {
    }

    final List<GuideContent.Chapter> chapters;
    final List<Page> pages = new ArrayList<>();
    final int[] chapterStart;

    private final GuideScreen screen;
    private final int width;
    private final int height;
    private List<Placed> current = new ArrayList<>();
    private int y;
    private int chapter = -1;

    private GuideBook(GuideScreen screen, List<GuideContent.Chapter> chapters, int width, int height) {
        this.screen = screen;
        this.chapters = chapters;
        this.width = width;
        this.height = height;
        this.chapterStart = new int[chapters.size()];
    }

    static GuideBook build(GuideScreen screen, List<GuideContent.Chapter> chapters, int width, int height) {
        GuideBook book = new GuideBook(screen, chapters, width, height);
        book.layout();
        return book;
    }

    int spreads() {
        return pages.size() / 2;
    }

    private void layout() {
        List<GuideElement> cover = new ArrayList<>(List.of(new Emblem(),
                new CenteredText(Component.translatable("guide.dimensionalfluxminer.cover.title"), GuideElements.HEADING),
                new CenteredText(Component.translatable("guide.dimensionalfluxminer.cover.subtitle"), GuideElements.MUTED)));
        String version = guideVersion();
        if (version != null) {
            cover.add(new CenteredText(Component.translatable("guide.dimensionalfluxminer.cover.version", version), GuideElements.MUTED));
        }
        cover.add(new GuideElements.Spacer(2));
        cover.add(new GuideElements.Text(Component.translatable("guide.dimensionalfluxminer.cover.intro")));
        for (GuideElement e : cover) {
            add(e, null);
        }
        closePage();
        add(new GuideElements.Heading(Component.translatable("guide.dimensionalfluxminer.index.title")), null);
        add(new Index(this), null);
        add(new GuideElements.Text(Component.translatable("guide.dimensionalfluxminer.index.howto")), null);
        closePage();
        for (int c = 0; c < chapters.size(); c++) {
            chapter = -1;
            if (pages.size() % 2 == 1) {
                decoratedPage();
            }
            chapter = c;
            chapterStart[c] = pages.size();
            GuideContent.Chapter ch = chapters.get(c);
            add(new GuideElements.ChapterTitle(ch.icon(), Component.translatable("guide.dimensionalfluxminer.chapter." + ch.id())), null);
            List<GuideElement> elements = ch.elements();
            for (int i = 0; i < elements.size(); i++) {
                add(elements.get(i), i + 1 < elements.size() ? elements.get(i + 1) : null);
            }
            closePage();
        }
        chapter = -1;
        if (pages.size() % 2 == 1) {
            decoratedPage();
        }
    }

    /**
     * The guide's own version: the guideVersion property of the mod metadata (guide_version in gradle.properties),
     * which changes only when the guide's information changes. Null when the metadata has none.
     */
    static String guideVersion() {
        return ModList.get().getModContainerById(DimensionalFluxMiner.MOD_ID)
                .map(container -> container.getModInfo().getModProperties().get("guideVersion"))
                .map(Objects::toString)
                .filter(value -> !value.isBlank())
                .orElse(null);
    }

    private void decoratedPage() {
        current.add(new Placed(new Illustration(pages.size() / 2 % 2), 0, height));
        closePage();
    }

    private void add(GuideElement element, GuideElement next) {
        if (element instanceof GuideElements.Text text) {
            addLines(text.lines(screen, width));
            return;
        }
        if (element instanceof GuideElements.Table table) {
            addTable(table);
            return;
        }
        int h = element.height(screen, width);
        if (h <= 0) {
            return;
        }
        int need = h;
        if (element instanceof GuideElements.Heading && next != null) {
            // Keep a heading with the start of what follows it.
            need += GAP + Math.min(height / 2, firstPart(next));
        }
        if (y > 0 && y + need > height) {
            closePage();
        }
        current.add(new Placed(element, y, h));
        y += h + GAP;
    }

    private int firstPart(GuideElement next) {
        if (next instanceof GuideElements.Text text) {
            return Math.min(2, text.lines(screen, width).size()) * GuideElements.LINE;
        }
        return next.height(screen, width);
    }

    private void addLines(List<FormattedCharSequence> lines) {
        int index = 0;
        while (index < lines.size()) {
            int room = (height - y) / GuideElements.LINE;
            int left = lines.size() - index;
            // Never leave a single line of a longer paragraph at the foot of a page.
            if (room <= 0 || (room == 1 && left > 1 && y > 0)) {
                closePage();
                continue;
            }
            int take = Math.min(room, left);
            List<FormattedCharSequence> part = List.copyOf(lines.subList(index, index + take));
            current.add(new Placed(new GuideElements.Lines(part), y, take * GuideElements.LINE));
            y += take * GuideElements.LINE;
            index += take;
            if (index < lines.size()) {
                closePage();
            } else {
                y += GAP;
            }
        }
    }

    /** A table that does not fit continues on the next pages, with its header on each part. */
    private void addTable(GuideElements.Table table) {
        int total = table.rowCount();
        int from = 0;
        do {
            int room = (height - y - 3) / GuideElements.Table.ROW - 1;
            // Never start a table with fewer than three rows at the foot of a page.
            if (y > 0 && room < Math.min(3, total - from)) {
                closePage();
                continue;
            }
            int take = Math.min(Math.max(1, room), total - from);
            GuideElement part = take == total ? table : table.slice(from, from + take);
            int h = part.height(screen, width);
            current.add(new Placed(part, y, h));
            y += h + GAP;
            from += take;
            if (from < total) {
                closePage();
            }
        } while (from < total);
    }

    private void closePage() {
        if (current.isEmpty()) {
            return;
        }
        pages.add(new Page(chapter, current));
        current = new ArrayList<>();
        y = 0;
    }

    // ------------------------------------------------------------------ front matter and decoration

    //? if >=26.1 {
    /** The mod icon on the cover, centered. */
    record Emblem() implements GuideElement {
    //?} else {
    /*/^* The core seal of the cover, centered. ^/
    record Emblem() implements GuideElement {
    *///?}
        @Override
        public int height(GuideScreen screen, int width) {
            return 34;
        }

        @Override
        //? if >=26.1 {
        public void render(GuideScreen screen, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY) {
            g.blit(RenderPipelines.GUI_TEXTURED, ICON, x + (width - 32) / 2, y + 1, 0, 0, 32, 32, 64, 64, 64, 64);
        //?} else {
        /*public void render(GuideScreen screen, GuiGraphics g, int x, int y, int width, int mouseX, int mouseY) {
            g.blit(TEXTURE, x + (width - 32) / 2, y + 1, 32, 32, 32, 64, 16, 16, 128, 128);
        *///?}
        }
    }

    record CenteredText(Component text, int color) implements GuideElement {
        @Override
        public int height(GuideScreen screen, int width) {
            return 11;
        }

        @Override
        //? if >=26.1 {
        public void render(GuideScreen screen, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY) {
        //?} else {
        /*public void render(GuideScreen screen, GuiGraphics g, int x, int y, int width, int mouseX, int mouseY) {
        *///?}
            screen.fittedText(g, text, x, y + 1, width, color, true);
        }
    }

    /** One of the book's page illustrations covering the whole page that would otherwise stay blank. */
    record Illustration(int variant) implements GuideElement {
        @Override
        public int height(GuideScreen screen, int width) {
            return 0;
        }

        @Override
        //? if >=26.1 {
        public void render(GuideScreen screen, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY) {
        //?} else {
        /*public void render(GuideScreen screen, GuiGraphics g, int x, int y, int width, int mouseX, int mouseY) {
        *///?}
            int u = variant == 0 ? 64 : 96;
            //? if >=26.1 {
            g.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, x - GuideScreen.PAD_X, y - GuideScreen.PAD_TOP, u, 0, screen.pageWidth(), screen.pageHeight(), 32, 48, 128, 128);
            //?} else {
            /*g.blit(TEXTURE, x - GuideScreen.PAD_X, y - GuideScreen.PAD_TOP, screen.pageWidth(), screen.pageHeight(), u, 0, 32, 48, 128, 128);
            *///?}
        }
    }

    /** The contents: one line per chapter with its page number; clicking a line turns the book to it. */
    static final class Index implements GuideElement {
        private static final int ROW = 14;
        private static final int MIN_ROW = 11;
        /** The index title above the list, with its gap. */
        private static final int TITLE_ROOM = 20;
        private final GuideBook book;

        Index(GuideBook book) {
            this.book = book;
        }

        /** Row height: 14 px, tighter when that would not fit every chapter on the page under the title. */
        private int row() {
            return Math.max(MIN_ROW, Math.min(ROW, (book.height - TITLE_ROOM) / book.chapters.size()));
        }

        @Override
        public int height(GuideScreen screen, int width) {
            return book.chapters.size() * row();
        }

        @Override
        //? if >=26.1 {
        public void render(GuideScreen screen, GuiGraphicsExtractor g, int x, int y, int width, int mouseX, int mouseY) {
        //?} else {
        /*public void render(GuideScreen screen, GuiGraphics g, int x, int y, int width, int mouseX, int mouseY) {
        *///?}
            int row = row();
            for (int c = 0; c < book.chapters.size(); c++) {
                int ry = y + c * row;
                boolean over = mouseX >= x && mouseX < x + width && mouseY >= ry && mouseY < ry + row;
                if (over) {
                    g.fill(x - 2, ry, x + width + 2, ry + row, GuideElements.TINT);
                }
                //? if >=26.1 {
                g.pose().pushMatrix();
                g.pose().translate(x, ry + (row - 13) / 2.0F);
                g.pose().scale(0.8125F, 0.8125F);
                g.item(book.chapters.get(c).icon().get(), 0, 0);
                g.pose().popMatrix();
                //?} else {
                /*g.pose().pushPose();
                g.pose().translate(x, ry + (row - 13) / 2.0F, 0);
                g.pose().scale(0.8125F, 0.8125F, 1.0F);
                g.renderItem(book.chapters.get(c).icon().get(), 0, 0);
                g.pose().popPose();
                *///?}
                String page = Integer.toString(book.chapterStart[c] + 1);
                int pageW = screen.font().width(page);
                int ty = ry + (row - 8) / 2;
                screen.fittedText(g, Component.translatable("guide.dimensionalfluxminer.chapter." + book.chapters.get(c).id()), x + 18,
                        ty, width - 24 - pageW, over ? GuideElements.HEADING : GuideElements.BODY);
                //? if >=26.1 {
                g.text(screen.font(), page, x + width - pageW, ty, GuideElements.MUTED, false);
                //?} else {
                /*g.drawString(screen.font(), page, x + width - pageW, ty, GuideElements.MUTED, false);
                *///?}
            }
        }

        @Override
        public boolean click(GuideScreen screen, double mouseX, double mouseY, int x, int y, int width, int button) {
            int c = (int) ((mouseY - y) / row());
            if (c < 0 || c >= book.chapters.size() || mouseX < x || mouseX >= x + width) {
                return false;
            }
            screen.turnTo(book.chapterStart[c] / 2);
            return true;
        }
    }
}
