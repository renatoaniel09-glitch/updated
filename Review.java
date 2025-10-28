public class Review implements java.io.Serializable {
    private final String reviewerName;
    private int stars; // Changed from final
    private String comment; // Changed from final
    private byte[] photoData;
    private String photoFileName;
    private byte[] videoData;
    private String videoFileName;

    public Review(String reviewerName, int stars, String comment)
    {
        this.reviewerName = reviewerName;
        this.stars = stars;
        this.comment = comment;
    }

    public String getReviewerName() { return reviewerName; }
    public int getStars() { return stars; }
    public String getComment() { return comment; }

    public void setPhotoData(byte[] data) { this.photoData = data; }
    public byte[] getPhotoData() { return photoData; }

    public void setPhotoFileName(String name) { this.photoFileName = name; }
    public String getPhotoFileName() { return photoFileName; }

    public void setVideoData(byte[] data) { this.videoData = data; }
    public byte[] getVideoData() { return videoData; }

    public void setVideoFileName(String name) { this.videoFileName = name; }
    public String getVideoFileName() { return videoFileName; }
    public void setStars(int stars) { this.stars = stars; }
    public void setComment(String comment) { this.comment = comment; }
}