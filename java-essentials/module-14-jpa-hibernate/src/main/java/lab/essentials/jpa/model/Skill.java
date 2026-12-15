package lab.essentials.jpa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.Table;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "skill")
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @ManyToMany(mappedBy = "skills")
    private Set<Seller> sellers = new LinkedHashSet<>();

    protected Skill() {
    }

    public Skill(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Seller> getSellers() {
        return Collections.unmodifiableSet(sellers);
    }

    void attach(Seller seller) {
        sellers.add(seller);
    }

    void detach(Seller seller) {
        sellers.remove(seller);
    }
}
