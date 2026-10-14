package com.guvi.recommendation.controller;

import com.guvi.recommendation.model.MediaType;
import com.guvi.recommendation.model.Product;
import com.guvi.recommendation.repository.ProductRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/products")
@CrossOrigin(origins = "*")
public class ProductApiController {

    private final ProductRepository productRepository;

    public ProductApiController(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @GetMapping
    public ResponseEntity<List<Product>> getMediaCatalog(
            @RequestParam(required = false) String mediaType,
            @RequestParam(required = false) String genre,
            @RequestParam(required = false) String era,
            @RequestParam(required = false) String country,
            @RequestParam(required = false) String language,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) String search) {

        List<Product> list = productRepository.findAll();

        if (minRating != null && minRating > 0) {
            list = list.stream()
                    .filter(p -> p.getRating() != null && p.getRating() >= minRating)
                    .collect(Collectors.toList());
        }

        if (mediaType != null && !mediaType.equalsIgnoreCase("ALL") && !mediaType.trim().isEmpty()) {
            list = list.stream()
                    .filter(p -> p.getMediaType().name().equalsIgnoreCase(mediaType.trim()))
                    .collect(Collectors.toList());
        }

        if (genre != null && !genre.equalsIgnoreCase("ALL") && !genre.trim().isEmpty()) {
            list = list.stream()
                    .filter(p -> p.getGenres() != null && p.getGenres().stream().anyMatch(g -> g.equalsIgnoreCase(genre.trim())))
                    .collect(Collectors.toList());
        }

        if (era != null && !era.equalsIgnoreCase("ALL") && !era.trim().isEmpty()) {
            list = list.stream()
                    .filter(p -> p.getEra() != null && p.getEra().equalsIgnoreCase(era.trim()))
                    .collect(Collectors.toList());
        }

        if (country != null && !country.equalsIgnoreCase("ALL") && !country.trim().isEmpty()) {
            list = list.stream()
                    .filter(p -> p.getCountry() != null && p.getCountry().equalsIgnoreCase(country.trim()))
                    .collect(Collectors.toList());
        }

        if (language != null && !language.equalsIgnoreCase("ALL") && !language.trim().isEmpty()) {
            list = list.stream()
                    .filter(p -> p.getLanguage() != null && p.getLanguage().equalsIgnoreCase(language.trim()))
                    .collect(Collectors.toList());
        }

        if (search != null && !search.trim().isEmpty()) {
            String q = search.trim().toLowerCase();
            list = list.stream()
                    .filter(p -> (p.getTitle() != null && p.getTitle().toLowerCase().contains(q))
                            || (p.getDirector() != null && p.getDirector().toLowerCase().contains(q))
                            || (p.getCast() != null && p.getCast().stream().anyMatch(c -> c.toLowerCase().contains(q)))
                            || (p.getDescription() != null && p.getDescription().toLowerCase().contains(q)))
                    .collect(Collectors.toList());
        }

        return ResponseEntity.ok(list);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Product> getMediaById(@PathVariable Long id) {
        return productRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
