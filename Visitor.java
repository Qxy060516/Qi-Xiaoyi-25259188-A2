public class Visitor implements Comparable<Visitor> {
    private final int id;
    private String name;
    private int age;
    private boolean hasFastPass;

    public Visitor(int id, String name, int age, boolean hasFastPass) {
        this.id = id;
        this.name = name;
        this.age = age;
        this.hasFastPass = hasFastPass;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public boolean isHasFastPass() {
        return hasFastPass;
    }

    // Natural ordering by age (used by Collections.sort)
    @Override
    public int compareTo(Visitor other) {
        return Integer.compare(this.age, other.age);
    }

    // Two visitors are considered the same when their ids match
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Visitor visitor = (Visitor) o;
        return id == visitor.id;
    }

    // Must stay consistent with equals: hash on the id
    @Override
    public int hashCode() {
        return Integer.hashCode(id);
    }

    @Override
    public String toString() {
        return "Visitor{id=" + id + ", name='" + name + "', age=" + age + ", hasFastPass=" + hasFastPass + "}";
    }
}
