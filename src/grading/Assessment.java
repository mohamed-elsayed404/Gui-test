package grading;
public class Assessment implements Gradable {
    private String name;
    private AssessmentType type;
    private double maxScore;
    private double weight;
    public Assessment(String name, AssessmentType type, double maxScore, double weight) {
        this.name = name;
        this.type = type;
        this.maxScore = maxScore;
        this.weight = weight;
    }
    @Override
    public double getMaxScore() { return maxScore; }
    @Override
    public double getWeight() { return weight; }
    public String getName() { return name; }
    public AssessmentType getType() { return type; }
    @Override
    public String toString() {
        return name + " (" + type + ", max " + maxScore + ", weight " + weight + ")";
    }
}