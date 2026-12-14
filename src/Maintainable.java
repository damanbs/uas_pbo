public interface Maintainable {
    void reportIssue(String issue);
    void repair();
    boolean isOperational();
}
