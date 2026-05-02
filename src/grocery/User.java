package grocery;
import java.io.Serializable;

// ═══════════════════════════════════════════════
//  USER MODEL
// ═══════════════════════════════════════════════
class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private String username, password, fullName;
    private boolean isAdmin;

    public User(String username, String password, String fullName, boolean isAdmin) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.isAdmin  = isAdmin;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getFullName() { return fullName; }
    public boolean isAdmin()    { return isAdmin; }
    public void setPassword(String p) { this.password = p; }
}
