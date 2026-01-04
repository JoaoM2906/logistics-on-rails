package transport.us8;

public record PendingFreightDto(
        String id,          // ex: FR-2026-001
        String client,      // company short name
        String origin,      // facility name
        String destination, // facility name
        int weightKg,
        String type,        // description
        String status       // ex: URGENT / NORMAL
) {}
