package transport.calc;

import transport.domain.LineSegment;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

public class SmartDispatcher {

    // --- WEIGHTS (The sum does not need to be 100, these are relative values) ---
    // The Professor stated: "each criteria has a value". Here we define the importance.
    private static final double WEIGHT_URGENCY = 10.0;  // Time urgency is significant
    private static final double WEIGHT_SERVICE = 50.0;  // Service type (Passenger vs Freight)
    private static final double WEIGHT_SPEED = 0.5;     // Speed (Faster is better)

    // Inner class to hold the request with the calculated Score
    public static class DispatchRequest {
        public int trainId;
        public List<LineSegment> route;
        public LocalDateTime departureTime;
        public int servicePriority; // 1 = Low (Freight), 2 = High (Passenger), 3 = Emergency
        public double maxSpeed;     // Tie-breaker (faster trains flow better)

        public double finalScore;   // The result of the weighted formula

        public DispatchRequest(int trainId, List<LineSegment> route, LocalDateTime departureTime, int servicePriority, double maxSpeed) {
            this.trainId = trainId;
            this.route = route;
            this.departureTime = departureTime;
            this.servicePriority = servicePriority;
            this.maxSpeed = maxSpeed;
            this.finalScore = calculateScore();
        }

        private double calculateScore() {
            // CRITERIA 1: SERVICE (Priority given by the Manager)
            // Ex: Freight (1) * 50 = 50 pts | Passenger (2) * 50 = 100 pts
            double scoreService = this.servicePriority * WEIGHT_SERVICE;

            // CRITERIA 2: SPEED
            // Ex: 100 km/h * 0.5 = 50 pts | 200 km/h * 0.5 = 100 pts
            // Faster trains gain points to clear the tracks quicker.
            double scoreSpeed = this.maxSpeed * WEIGHT_SPEED;

            // CRITERIA 3: TIME URGENCY (A bit more complex)
            // The "earlier" the departure relative to a base time, the more points it gets.
            // Trick: We subtract the departure time from a fixed value to invert it (Earlier = Higher Score).
            // Simplifying: Base points (day minutes) minus minutes elapsed since midnight.
            long minutesFromMidnight = (departureTime.getHour() * 60) + departureTime.getMinute();
            double scoreTime = (24 * 60 - minutesFromMidnight) * 0.5; // (Remaining minutes in the day) * Weight

            // WEIGHTED SUM (The Professor's Formula)
            return scoreService + scoreSpeed + scoreTime;
        }
    }

    /**
     * Sorts the list of trains based on the calculated Score.
     * The train with the HIGHEST score is placed first in the list.
     */
    public static void sortTrains(List<DispatchRequest> requests) {
        requests.sort(Comparator.comparingDouble((DispatchRequest r) -> r.finalScore).reversed());
    }
}