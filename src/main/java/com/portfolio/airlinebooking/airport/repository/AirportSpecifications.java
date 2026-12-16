package com.portfolio.airlinebooking.airport.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.portfolio.airlinebooking.airport.entity.Airport;
import com.portfolio.airlinebooking.airport.entity.AirportStatus;

// Menyusun WHERE secara dinamis: hanya filter yang diisi yang ikut ke query.
public final class AirportSpecifications {

    private AirportSpecifications() { }

    public static Specification<Airport> matching(String q, AirportStatus status, String countryCode) {
        Specification<Airport> spec = all();
        if (q != null) {
            spec = spec.and(textContains(q));
        }
        if (status != null) {
            spec = spec.and(statusIs(status));
        }
        if (countryCode != null) {
            spec = spec.and(countryIs(countryCode));
        }
        return spec;
    }

    private static Specification<Airport> all() {
        return (root, query, cb) -> cb.conjunction(); // kondisi selalu benar
    }

    private static Specification<Airport> statusIs(AirportStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<Airport> countryIs(String countryCode) {
        return (root, query, cb) -> cb.equal(root.get("countryCode"), countryCode);
    }

    private static Specification<Airport> textContains(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("iataCode")), pattern, '\\'),
                cb.like(cb.lower(root.get("icaoCode")), pattern, '\\'),
                cb.like(cb.lower(root.get("name")), pattern, '\\'),
                cb.like(cb.lower(root.get("city")), pattern, '\\'));
    }

    // % dan _ adalah karakter khusus LIKE. Tanpa escape, q=% akan mencocokkan semua baris.
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}