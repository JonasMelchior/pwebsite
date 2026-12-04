package org.jonas.service;

import jakarta.enterprise.context.ApplicationScoped;
import org.commonmark.Extension;
import org.commonmark.ext.front.matter.YamlFrontMatterExtension;
import org.commonmark.ext.front.matter.YamlFrontMatterVisitor;
import org.commonmark.node.Node;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jboss.logging.Logger;
import org.jonas.model.Wishlist;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Renders the single wishlist markdown file at content/wishlist/wishlist.md.
 * Images referenced from it are served from the same folder via /wishlist/assets/{filename}.
 */
@ApplicationScoped
public class WishlistService {

    private static final Logger LOG = Logger.getLogger(WishlistService.class);
    private static final String ASSET_BASE_URL = "/wishlist/assets/";
    private final Path wishlistDir = Path.of("content/wishlist");
    private final Path wishlistFile = wishlistDir.resolve("wishlist.md");
    private final Parser parser;
    private final HtmlRenderer renderer;

    public WishlistService() {
        List<Extension> extensions = List.of(YamlFrontMatterExtension.create());
        this.parser = Parser.builder().extensions(extensions).build();
        this.renderer = HtmlRenderer.builder().extensions(extensions).build();
    }

    public Optional<Wishlist> getWishlist() {
        if (!Files.isRegularFile(wishlistFile)) {
            return Optional.empty();
        }
        try {
            String raw = Files.readString(wishlistFile);
            Node document = parser.parse(ProjectService.preprocessMarkdownContent(raw, ASSET_BASE_URL));

            YamlFrontMatterVisitor visitor = new YamlFrontMatterVisitor();
            document.accept(visitor);
            Map<String, List<String>> metadata = visitor.getData();

            return Optional.of(new Wishlist(
                    getFirst(metadata, "title", "Wishlist"),
                    getFirst(metadata, "description", ""),
                    getFirst(metadata, "date", ""),
                    renderer.render(document)));
        } catch (IOException e) {
            LOG.errorf("Error reading wishlist %s: %s", wishlistFile, e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<Path> getAssetPath(String filename) {
        String safeFilename = filename.replaceAll("[^a-zA-Z0-9._-]", "");
        if (safeFilename.isBlank() || safeFilename.toLowerCase().endsWith(".md")) {
            return Optional.empty();
        }
        Path file = wishlistDir.resolve(safeFilename);
        return Files.isRegularFile(file) ? Optional.of(file) : Optional.empty();
    }

    private String getFirst(Map<String, List<String>> map, String key, String fallback) {
        List<String> list = map.get(key);
        if (list != null && !list.isEmpty() && list.get(0) != null) {
            return list.get(0).trim();
        }
        return fallback;
    }
}
