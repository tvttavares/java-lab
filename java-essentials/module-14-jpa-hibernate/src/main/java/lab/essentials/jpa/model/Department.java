package lab.essentials.jpa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "department")
public class Department {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    // Inverse side: Seller.department owns the foreign key. Shared sellers are not cascade-deleted.
    @OneToMany(mappedBy = "department")
    private List<Seller> sellers = new ArrayList<>();

    protected Department() {
    }

    public Department(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Seller> getSellers() {
        return Collections.unmodifiableList(sellers);
    }

    void attach(Seller seller) {
        sellers.add(seller);
    }

    void detach(Seller seller) {
        sellers.remove(seller);
    }
}
