package lab.essentials.jpa.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "seller")
public class Seller {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "birth_date", nullable = false)
    private LocalDate birthDate;

    @Column(name = "base_salary", nullable = false, precision = 12, scale = 2)
    private BigDecimal baseSalary;

    @Version
    private long version;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    // The profile is privately owned; removing it from this relationship deletes its row.
    @OneToOne(mappedBy = "seller", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private SellerProfile profile;

    // Skills are shared. Removing a seller must not delete the skill catalog.
    @ManyToMany
    @JoinTable(name = "seller_skill",
            joinColumns = @JoinColumn(name = "seller_id"),
            inverseJoinColumns = @JoinColumn(name = "skill_id"))
    private Set<Skill> skills = new LinkedHashSet<>();

    protected Seller() {
    }

    public Seller(String name, String email, LocalDate birthDate, BigDecimal baseSalary, Department department) {
        rename(name);
        this.email = Objects.requireNonNull(email, "email");
        this.birthDate = Objects.requireNonNull(birthDate, "birthDate");
        changeSalary(baseSalary);
        moveTo(department);
    }

    public void rename(String name) {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("Seller name must not be blank");
        }
        this.name = name;
    }

    public void changeSalary(BigDecimal baseSalary) {
        Objects.requireNonNull(baseSalary, "baseSalary");
        if (baseSalary.signum() < 0) {
            throw new IllegalArgumentException("Salary must not be negative");
        }
        this.baseSalary = baseSalary;
    }

    public void moveTo(Department department) {
        Objects.requireNonNull(department, "department");
        if (this.department == department) {
            return;
        }
        if (this.department != null) {
            this.department.detach(this);
        }
        this.department = department;
        department.attach(this);
    }

    public void setProfile(SellerProfile profile) {
        if (this.profile == profile) {
            return;
        }
        if (profile != null && profile.getSeller() != null && profile.getSeller() != this) {
            throw new IllegalArgumentException("A profile cannot be shared between sellers");
        }
        if (this.profile != null) {
            this.profile.attach(null);
        }
        this.profile = profile;
        if (profile != null) {
            profile.attach(this);
        }
    }

    public void addSkill(Skill skill) {
        Objects.requireNonNull(skill, "skill");
        if (skills.add(skill)) {
            skill.attach(this);
        }
    }

    public void removeSkill(Skill skill) {
        if (skills.remove(skill)) {
            skill.detach(this);
        }
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public BigDecimal getBaseSalary() {
        return baseSalary;
    }

    public long getVersion() {
        return version;
    }

    public Department getDepartment() {
        return department;
    }

    public SellerProfile getProfile() {
        return profile;
    }

    public Set<Skill> getSkills() {
        return Collections.unmodifiableSet(skills);
    }
}
