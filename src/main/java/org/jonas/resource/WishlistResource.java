package org.jonas.resource;

import io.quarkus.qute.Location;
import io.quarkus.qute.Template;
import io.quarkus.qute.TemplateInstance;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.jonas.model.Wishlist;
import org.jonas.service.WishlistService;

import java.io.IOException;
import java.nio.file.Files;

@jakarta.ws.rs.Path("/wishlist")
public class WishlistResource {

    @Inject
    WishlistService wishlistService;

    @Inject
    @Location("wishlist.html")
    Template wishlistTemplate;

    @GET
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance getWishlist() {
        Wishlist wishlist = wishlistService.getWishlist()
                .orElseThrow(() -> new NotFoundException("Wishlist not found"));
        return wishlistTemplate.data("wishlist", wishlist);
    }

    @GET
    @jakarta.ws.rs.Path("/assets/{filename}")
    public Response getAsset(@PathParam("filename") String filename) throws IOException {
        java.nio.file.Path assetPath = wishlistService.getAssetPath(filename)
                .orElseThrow(() -> new NotFoundException("Asset not found: " + filename));

        String probeType = Files.probeContentType(assetPath);
        return Response.ok(Files.readAllBytes(assetPath))
                .header("Content-Type", probeType != null ? probeType : "application/octet-stream")
                .header("Cache-Control", "public, max-age=86400")
                .build();
    }
}
