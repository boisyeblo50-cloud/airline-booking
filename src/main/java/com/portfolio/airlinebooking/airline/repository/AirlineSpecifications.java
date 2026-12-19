package com.portfolio.airlinebooking.airline.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.portfolio.airlinebooking.airline.entity.Airline;
import com.portfolio.airlinebooking.airline.entity.AirlineStatus;

// Menyusun WHERE secara dinamis: hanya filter yang diisi yang ikut ke query.
public final class AirlineSpecifications {

    private AirlineSpecifications() { }

    public static Specification<Airline> matching(String q, AirlineStatus status, String countryCode) {
        Specification<Airline> spec = all();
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

    private static Specification<Airline> all() {
        return (root, query, cb) -> cb.conjunction(); // kondisi selalu benar
    }

    private static Specification<Airline> statusIs(AirlineStatus status) {
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static Specification<Airline> countryIs(String countryCode) {
        return (root, query, cb) -> cb.equal(root.get("countryCode"), countryCode);
    }

    private static Specification<Airline> textContains(String text) {
        String pattern = "%" + escapeLike(text.toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("iataCode")), pattern, '\\'),
                cb.like(cb.lower(root.get("icaoCode")), pattern, '\\'),
                cb.like(cb.lower(root.get("name")), pattern, '\\'));
    }

    // % dan _ adalah karakter khusus LIKE. Tanpa escape, q=% akan mencocokkan semua baris.
    private static String escapeLike(String text) {
        return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}