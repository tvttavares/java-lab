package lab.essentials.jpa.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.util.Objects;

@Entity
@Table(name = "seller_profile")
public class SellerProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 500)
    private String biography;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seller_id", nullable = false, unique = true)
    private Seller seller;

    protected SellerProfile() {
    }

    public SellerProfile(String biography) {
        this.biography = Objects.requireNonNull(biography, "biography");
    }

    public Long getId() {
        return id;
    }

    public String getBiography() {
        return biography;
    }

    public Seller getSeller() {
        return seller;
    }

    void attach(Seller seller) {
        this.seller = seller;
    }
}
