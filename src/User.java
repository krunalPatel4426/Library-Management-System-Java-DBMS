import java.sql.Timestamp;

public class User {
    private int id;
    private String name;
    private String password;
    private Timestamp membershipEnd;

    public User(int id, String name, String password, Timestamp membershipEnd) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.membershipEnd = membershipEnd;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public Timestamp getMembershipEnd() {
        return membershipEnd;
    }

    public void setMembershipEnd(Timestamp membershipEnd) {
        this.membershipEnd = membershipEnd;
    }
}
