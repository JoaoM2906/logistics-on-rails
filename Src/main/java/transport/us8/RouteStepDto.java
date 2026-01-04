package transport.us8;

public record RouteStepDto(
        long sequence,
        String station,
        String action,   // LOAD / PASS / WAIT / UNLOAD
        String cargo,    // ex: "500.0t simple"
        String time      // ex: "08:00"
) {}
