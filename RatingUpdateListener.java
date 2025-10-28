public interface RatingUpdateListener {
    void onRatingUpdated(String productName, double newAverage, java.util.Map<String, java.util.List<Review>> updatedReviews);
}
